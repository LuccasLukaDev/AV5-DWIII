package com.autobots.comum.seguranca;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Import;

/** Coloque na classe principal de cada micro-serviço para ativar segurança JWT e o cliente do sistema. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(ConfiguracaoAutomanager.class)
public @interface HabilitarAutomanager {
}
