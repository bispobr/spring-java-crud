package com.spring.crud.config;

import com.spring.crud.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CargaDemonstrativaProfileTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(CargaDemonstrativa.class)
            .withBean(ProdutoRepository.class, () -> mock(ProdutoRepository.class));

    @Test
    void naoDeveRegistrarCargaSemPerfilDemo() {
        contextRunner
                .withInitializer(context ->
                        context.getEnvironment().setActiveProfiles("test"))
                .run(context -> assertThat(context)
                        .doesNotHaveBean(CargaDemonstrativa.class));
    }

    @Test
    void deveRegistrarCargaQuandoPerfilDemoEstiverAtivoForaDeProducao() {
        contextRunner
                .withInitializer(context ->
                        context.getEnvironment().setActiveProfiles("test", "demo"))
                .run(context -> assertThat(context)
                        .hasSingleBean(CargaDemonstrativa.class));
    }

    @Test
    void naoDeveRegistrarCargaQuandoPerfilDeProducaoEstiverAtivo() {
        contextRunner
                .withInitializer(context ->
                        context.getEnvironment().setActiveProfiles("demo", "prod"))
                .run(context -> assertThat(context)
                        .doesNotHaveBean(CargaDemonstrativa.class));
    }

    @Test
    void naoDeveRegistrarCargaQuandoPerfilProductionEstiverAtivo() {
        contextRunner
                .withInitializer(context ->
                        context.getEnvironment().setActiveProfiles("demo", "production"))
                .run(context -> assertThat(context)
                        .doesNotHaveBean(CargaDemonstrativa.class));
    }
}
