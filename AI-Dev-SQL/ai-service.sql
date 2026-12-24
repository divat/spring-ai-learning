SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_name LIKE 'ai_session%'
ORDER BY table_name;

SELECT * FROM ai_session where id='03136aae-f1b1-4f3e-a014-dd026acc61b1' order by created_at desc;

SELECT *
FROM ai_session_event
where session_id='03136aae-f1b1-4f3e-a014-dd026acc61b1'
ORDER BY seq desc;

select version();

show data_directory;

show config_file;



SELECT table_schema, table_name
FROM information_schema.tables
WHERE LOWER(table_name) LIKE '%session%';

SELECT current_database(), current_schema();

SELECT to_regclass('public.ai_session');


select * from ai_session;


SELECT
    pid,
    datname,
    usename,
    application_name,
    client_addr,
    state,
    query
FROM pg_stat_activity
WHERE query ILIKE '%AI_SESSION%'
ORDER BY query_start DESC;

SELECT
    pid,
    datname,
    usename,
    application_name,
    client_addr,
    state
FROM pg_stat_activity
WHERE datname IN ('ai_service', 'ragdb')
ORDER BY datname, pid;


SELECT
    current_database(),
    current_schema(),
    to_regclass('public.ai_session'),
    to_regclass('public.ai_session_index'),
    to_regclass('public.ai_session_event');

	SELECT *
FROM public.ai_session
LIMIT 1;

SHOW listen_addresses;

SHOW port;


GRANT USAGE ON SCHEMA public TO postgres;
GRANT SELECT, INSERT, UPDATE, DELETE
ON ALL TABLES IN SCHEMA public TO postgres;
GRANT USAGE, SELECT, UPDATE
ON ALL SEQUENCES IN SCHEMA public TO postgres;