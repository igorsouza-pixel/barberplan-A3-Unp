package com.barberplan.disponibilidade;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.barberplan.BancoEmbutidoConfig;
import com.barberplan.RelogioParadoConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import({BancoEmbutidoConfig.class, RelogioParadoConfig.class})
class DisponibilidadeControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void mostraOsServicosOriginaisComPrecoEDuracao() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Corte + Barba")))
                .andExpect(content().string(containsString("R$ 45,00")))
                .andExpect(content().string(containsString("60 min")));
    }

    @Test
    void mostraOsHorariosDaDataEscolhida() throws Exception {
        mvc.perform(get("/").param("servicoId", "1").param("data", "2027-01-05"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("terça-feira, 05/01/2027")))
                .andExpect(content().string(containsString(">08:00</a>")))
                .andExpect(content().string(not(containsString(">12:00</a>"))));
    }

    @Test
    void avisaQuandoNaoHaHorarios() throws Exception {
        mvc.perform(get("/").param("servicoId", "1").param("data", "2027-01-10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nenhum horário livre nesta data")));
    }

    @Test
    void respondeComErroDoClienteParaDadosInvalidos() throws Exception {
        mvc.perform(get("/").param("servicoId", "999").param("data", "2027-01-05"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/").param("servicoId", "1").param("data", "2027-02-31"))
                .andExpect(status().isBadRequest());
    }
}
