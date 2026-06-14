create schema if not exists to_do_list;

create table if not exists to_do_list.task
(
    id          uuid         not null default uuidV7(),
    title       varchar(100) not null,
    description varchar(500) null,
    completed   boolean      not null default false,
    created_at  timestamptz  not null default now(),
    due_date    date         null,
    priority    varchar      not null,
    tags        text[]       not null default '{}',

    constraint task_pkey primary key (id)
);

create index if not exists task_tags_idx on to_do_list.task using gin (tags);

create table if not exists to_do_list.task_attachment
(
    id         uuid        not null default uuidV7(),
    task_id    uuid        not null,
    filename   varchar     not null,
    stored_filename varchar not null,
    content_type varchar null,
    size bigint not null,
    uploaded_at timestamptz not null default now(),

    constraint task_attachment_id_pkey primary key (id),
    constraint task_attachment_task_id_fkey foreign key (task_id)
        references to_do_list.task(id) on delete cascade
);

create index if not exists task_attachment_task_id_idx on to_do_list.task_attachment using btree(task_id);
