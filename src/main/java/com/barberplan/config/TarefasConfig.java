package com.barberplan.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Liga as tarefas automáticas, como a exclusão diária de dados antigos. */
@Configuration
@EnableScheduling
public class TarefasConfig {
}
