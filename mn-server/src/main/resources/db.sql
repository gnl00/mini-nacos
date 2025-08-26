create table if not exists `configs` (
    `id` bigint not null primary key auto_increment,
    `app` varchar(64) not null,
    `env` varchar(64) not null,
    `ns` varchar(64) not null,
    `pkey` varchar(64) not null,
    `pval` varchar(128) null
);

insert into configs(app, env, ns, pkey, pval) values('app1', 'dev', 'public', 'mn-config.a', 'dev100');
insert into configs(app, env, ns, pkey, pval) values('app1', 'dev', 'public', 'mn-config.b', 'http://localhost:8192');
insert into configs(app, env, ns, pkey, pval) values('app1', 'dev', 'public', 'mn-config.c', 'cc100');