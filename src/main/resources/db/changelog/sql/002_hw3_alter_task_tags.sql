alter table to_do_list.task
    alter column tags drop default;

alter table to_do_list.task
    alter column tags type jsonb
        using to_jsonb(tags);

alter table to_do_list.task
    alter column tags set default '[]'::jsonb;