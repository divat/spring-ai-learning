package com.dhivakar.ai.service.capability.expense;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.dhivakar.ai.dto.CreateAIResponse;
import com.dhivakar.ai.dto.ExpenseQueryContext;
import com.dhivakar.ai.exception.ContextBudgetExceededException;
import com.dhivakar.ai.integration.expense.ExpenseServiceClient;
import com.dhivakar.ai.integration.expense.dto.ExpenseContextTestData;
import com.dhivakar.ai.integration.expense.dto.ExpenseRecord;
import com.dhivakar.ai.integration.expense.dto.ExpenseSearchResponse;
import com.dhivakar.ai.integration.reference.CategoryResolver;
import com.dhivakar.ai.service.context.ContextAnalysis;
import com.dhivakar.ai.service.context.ContextManager;
import com.dhivakar.ai.service.intent.IntentCapability;
import com.dhivakar.ai.service.promptbuilder.ExpenseQueryPromptBuilder;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class ExpenseQueryIntentService implements IntentCapability {

   private static final Logger log = LoggerFactory.getLogger(ExpenseQueryIntentService.class);

    private final ChatClient chatClient;
    private final ExpenseQueryPromptBuilder expenseQueryPromptBuilder;
    private final ExpenseServiceClient expenseServiceClient;
    private final ExpenseQueryDateResolver expenseQueryDateResolver;
    private final ObjectMapper objectMapper;
    private final CategoryResolver categoryResolver;
    private final ContextManager contextManager;

    @Value("classpath:/prompts/capabilities/expense/query.st")
    private Resource expenseQueryprompt;

    @Value("classpath:/prompts/capabilities/expense/query/parameter-extraction.st")
    private Resource parameterExtractionPrompt;

    @Value("${app.ai.context.test-large-expense-data:false}")
    private boolean testLargeExpenseData;

    public ExpenseQueryIntentService(
        ChatClient chatClient,
        ExpenseQueryPromptBuilder expenseQueryPromptBuilder,
        ExpenseServiceClient expenseServiceClient,
        ExpenseQueryDateResolver expenseQueryDateResolver,
        ObjectMapper objectMapper,
        CategoryResolver categoryResolver,
        ContextManager contextManager) {

        this.chatClient = chatClient;
        this.expenseQueryPromptBuilder = expenseQueryPromptBuilder;
        this.expenseServiceClient = expenseServiceClient;
        this.expenseQueryDateResolver = expenseQueryDateResolver;
        this.objectMapper = objectMapper;
        this.categoryResolver = categoryResolver;
        this.contextManager = contextManager;
    }


    
    @Override
    public CreateAIResponse execute(
            String conversationId,
            String message,
            ExpenseQueryContext context) {

        // 1. Validate extracted parameters.
        validateQueryContext(context);

        // 2. Resolve the primary month into a date range.
        ExpenseQueryDateResolver.DateRange primaryRange =
                expenseQueryDateResolver.resolve(
                        context.month(),
                        context.year()
                );

        // 3. Retrieve primary-period expenses.
        String categoryCode = categoryResolver.resolve(context.category());

        List<ExpenseRecord> primaryExpenses = fetchExpenses(
            categoryCode,
            primaryRange
        );

        List<ExpenseRecord> comparisonExpenses = List.of();

        // 4. Retrieve comparison-period expenses if required.
        if (context.comparisonRequired()) {

            ExpenseQueryDateResolver.DateRange comparisonRange =
                    expenseQueryDateResolver.resolve(
                            context.comparisonMonth(),
                            context.year()
                    );

            comparisonExpenses = fetchExpenses(
                    categoryCode,
                    comparisonRange
            );
        }

        // 5. Handle the case where neither period has records.
        if (primaryExpenses.isEmpty()
                && comparisonExpenses.isEmpty()) {

            String response = context.comparisonRequired()
                    ? "No " + context.category().toLowerCase()
                        + " expenses found for "
                        + context.month() + " and "
                        + context.comparisonMonth() + " "
                        + context.year() + "."
                    : "No " + context.category().toLowerCase()
                        + " expenses found for "
                        + context.month() + " "
                        + context.year() + ".";

            return new CreateAIResponse(conversationId, response);
        }

        // 6. Build the final response prompt.
        String systemPrompt = expenseQueryPromptBuilder.build(context);

        String expenseData = buildExpenseData(
                primaryExpenses,
                comparisonExpenses,
                context
        );

        if (testLargeExpenseData && !primaryExpenses.isEmpty()) {
                List<ExpenseRecord> testExpenses =
                        ExpenseContextTestData.generate(primaryExpenses);

                expenseData = buildExpenseData(
                        testExpenses,
                        List.of(),
                        context
                );
        }

        String userMessage = """
                        User request:
                        %s

                        Actual expense records retrieved from Expense Service:
                        %s

                        
                        Rules:
                        - Present the answer in a clear, natural, human-readable format (such as short sentences to make the human understand).
                        - Do NOT output raw JSON, code blocks, or technical field names.
                        - Do NOT invent or assume any expenses, amounts, dates, or totals not explicitly present in the records.
                        - If the records do not contain the answer, state that you do not have that information.
                        """.formatted(message, expenseData);

        //Context analysis
        ContextAnalysis analysis = contextManager.analyze(
                conversationId, systemPrompt, userMessage);

        log.info("Conversation ID: {}", conversationId);
        log.info("Input tokens: {}", analysis.inputTokenCount());
        log.info("Available budget: {}", analysis.availableInputBudget());
        log.info("Within budget: {}", analysis.withinBudget());

        if(!analysis.withinBudget()) {
             throw new ContextBudgetExceededException(
                analysis.inputTokenCount(), analysis.availableInputBudget()
            );
        }

        // 7. Generate the natural-language response using actual records.
        String answer = chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();

        return new CreateAIResponse(conversationId, answer);
    }


    private String buildExpenseData(
            List<ExpenseRecord> primaryExpenses,
            List<ExpenseRecord> comparisonExpenses,
            ExpenseQueryContext context) {

        try {
            if (!context.comparisonRequired()) {
                return """
                        Primary period: %s %s
                        Expenses:
                        %s
                        """.formatted(
                        context.month(),
                        context.year(),
                        objectMapper.writeValueAsString(primaryExpenses)
                );
            }

            return """
                    Primary period: %s %s
                    Primary expenses:
                    %s

                    Comparison period: %s %s
                    Comparison expenses:
                    %s
                    """.formatted(
                    context.month(),
                    context.year(),
                    objectMapper.writeValueAsString(primaryExpenses),
                    context.comparisonMonth(),
                    context.year(),
                    objectMapper.writeValueAsString(comparisonExpenses)
            );

        } catch (JacksonException exception) {
            throw new IllegalStateException(
                    "Unable to serialize expense records",
                    exception
            );
        }
    }




   /* @Override
    public CreateAIResponse execute(String conversationId, String message, ExpenseQueryContext context) {

         // 1. Extract structured parameters from the resolved request.
        //ExpenseQueryContext context = extractQueryContext(conversationId ,message);

         // 2. Validate the extracted parameters.
        validateQueryContext(context);

         // 3. Construct the dynamic system prompt.
        String systemPrompt = expenseQueryPromptBuilder.build(context);

        // 4. Execute the actual expense query interaction.
        String answer = chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .advisors(
                        SessionAdvisors.session(conversationId)
                )
                .call()
                .content();

        return new CreateAIResponse(
                conversationId,
                answer
        );
        

        //testing
        /*ExpenseQueryContext context = new ExpenseQueryContext(
                            "Food",
                            "December",
                            "2026",
                            false,
                            null
        );

        ExpenseQueryContext context1 = new ExpenseQueryContext(
                        "Food",
                        "December",
                        "2026",
                        true,
                        "November"
        );

        ExpenseQueryContext context2 = new ExpenseQueryContext(
                        "Food",
                        "December",
                        "2026",
                        true,
                        null
        );

        

        String systemPrompt = expenseQueryPromptBuilder.build(context);

        String systemPrompt1 = expenseQueryPromptBuilder.build(context1);

        

        System.out.println("1 :: " +systemPrompt);

        System.out.println("2 :: " +systemPrompt1);

        if (context2.comparisonRequired()
            && (context2.month() == null
            || context2.month().isBlank()
            || context2.comparisonMonth() == null
            || context2.comparisonMonth().isBlank())) {

            throw new IllegalArgumentException(
                "Both periods are required for expense comparison"
            );
        }

        String systemPrompt2 = expenseQueryPromptBuilder.build(context2);

        System.out.println("3 :: " +systemPrompt2);*/

        //PromptTemplate promptTemplate = new PromptTemplate(expenseQueryprompt);

       /*  String systemPrompt = promptTemplate.render(
           Map.of(
                "category", "Food",
                "month", "December",
                "year", "2026"
        ) 
        );*/

       /*String answer = chatClient.prompt()
                            //.system(systemPrompt)
                            .user(message)
                            .advisors(
                                SessionAdvisors.session(conversationId)
                            )
                            .call()
                            .content();

        return new CreateAIResponse(
            conversationId,
            "Expense Query capability received the LLM answer : " + answer
        ); */ 
    /*}*/



    private List<ExpenseRecord> fetchExpenses(
            String categoryCode,
            ExpenseQueryDateResolver.DateRange dateRange) {

        ExpenseSearchResponse response =
                expenseServiceClient.searchExpenses(
                        categoryCode,
                        dateRange.fromDate(),
                        dateRange.toDate()
                );

        if (response == null || !response.success()) {
            throw new IllegalStateException(
                    "Expense Service returned an unsuccessful response"
            );
        }

        return response.data() == null
                ? List.of()
                : response.data();
    }


    /**
     * 
     * @param conversationId
     * @param message
     * @return
     */
    private ExpenseQueryContext extractQueryContext(String conversationId ,String message) {

        return chatClient.prompt()
                .system(parameterExtractionPrompt)
                .user(message)
                .advisors(
                    SessionAdvisors.session(conversationId)
                )
                .call()
                .entity(ExpenseQueryContext.class);
    }

    
    private void validateQueryContext(ExpenseQueryContext context) {

        if (context == null) {
            throw new IllegalStateException(
                    "Unable to extract expense query parameters"
            );
        }

        if (context.category() == null || context.category().isBlank()) {
            throw new IllegalArgumentException(
                    "Expense category is required"
            );
        }

        if (context.month() == null || context.month().isBlank()
                || context.year() == null || context.year().isBlank()) {
            throw new IllegalArgumentException(
                    "Expense month and year are required"
            );
        }

        if (context.comparisonRequired()
                && (context.comparisonMonth() == null
                || context.comparisonMonth().isBlank())) {

            throw new IllegalArgumentException(
                    "Comparison month is required"
            );
        }
    }


}
