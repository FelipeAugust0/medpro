create table consultas (
    id bigint not null auto_increment,
    medico_id bigint not null,
    paciente_id bigint not null,
    data datetime not null,
    motivo_cancelamento varchar(30),
    primary key (id),
    constraint fk_consultas_medico foreign key (medico_id) references medicos(id),
    constraint fk_consultas_paciente foreign key (paciente_id) references pacientes(id)
);
create index idx_consultas_medico_data on consultas (medico_id, data);
create index idx_consultas_paciente_data on consultas (paciente_id, data);
