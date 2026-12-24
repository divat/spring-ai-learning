package com.dhivakar.ai.service.promptbuilder;

import com.dhivakar.ai.dto.ExpenseQueryContext;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ExpenseQueryPromptBuilder {

    @Value("classpath:/prompts/capabilities/expense/query/promptbuilder/base.st")
    private Resource basePromptResource;

    @Value("classpath:/prompts/capabilities/expense/query/promptbuilder/category.st")
    private Resource categoryPromptResource;

    @Value("classpath:/prompts/capabilities/expense/query/promptbuilder/period.st")
    private Resource periodPromptResource;

    @Value("classpath:/prompts/capabilities/expense/query/promptbuilder/comparision.st")
    private Resource comparisonPromptResource;

    public String build(ExpenseQueryContext context) {

        StringBuilder systemPrompt = new StringBuilder();

        // Base instructions are always included.
        systemPrompt.append(
                new PromptTemplate(basePromptResource).render()
        );

        // Include category instructions when category is supplied.
        if (context.category() != null
                && !context.category().isBlank()) {

            systemPrompt.append("\n\n")
                    .append(
                            new PromptTemplate(categoryPromptResource)
                                    .render(Map.of(
                                            "category", context.category()
                                    ))
                    );
        }

        // Include period instructions when period is supplied.
        if (context.month() != null
                && !context.month().isBlank()
                && context.year() != null
                && !context.year().isBlank()) {

            systemPrompt.append("\n\n")
                    .append(
                            new PromptTemplate(periodPromptResource)
                                    .render(Map.of(
                                            "month", context.month(),
                                            "year", context.year()
                                    ))
                    );
        }

        // Include comparison instructions only when required.
        if (context.comparisonRequired()) {

            systemPrompt.append("\n\n")
                    .append(
                            new PromptTemplate(comparisonPromptResource)
                                    .render(Map.of(
                                            "month1", context.month(),
                                            "month2", context.comparisonMonth()
                                    ))
                    );
        }

        return systemPrompt.toString();
    }
}
