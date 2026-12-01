package com.cloudtech.monitoramento;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.filter.CharacterEncodingFilter;

/**
 * Testes automatizados dos endpoints com JUnit 5 e MockMvc.
 *
 * Cada teste começa com os dados iniciais:
 *  - máquinas: 1 = Máquina CNC 01, 2 = Prensa Hidráulica 02
 *  - produção: 1 e 2, ambos da máquina 1 (12.5 kW / 150 peças e 10.0 kW / 120 peças)
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class MonitoramentoApiTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(new CharacterEncodingFilter("UTF-8", true))
                .build();
    }

    // ---------------------------------------------------------------
    // a) Página inicial, status, versão e documentação
    // ---------------------------------------------------------------

    @Test
    @DisplayName("GET / deve responder 200 com mensagem de boas-vindas")
    void paginaInicial() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Bem-vindo ao sistema de monitoramento de máquinas da CloudTech Solutions"));
    }

    @Test
    @DisplayName("GET /status deve retornar 200 e aplicação online")
    void statusOnline() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.mensagem").value("Aplicação de monitoramento em execução"));
    }

    @Test
    @DisplayName("GET /versao deve retornar 200 e a versão da aplicação")
    void versao() throws Exception {
        mockMvc.perform(get("/versao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value("1.0.0"));
    }

    @Test
    @DisplayName("GET /documentacao deve listar os endpoints")
    void documentacao() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints", hasItems(
                        "/", "/status", "/versao", "/maquinas", "/maquinas/cadastro", "/producao")));
    }

    @Test
    @DisplayName("GET /actuator/health deve retornar UP (monitoramento)")
    void healthCheck() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    // ---------------------------------------------------------------
    // Máquinas
    // ---------------------------------------------------------------

    @Test
    @DisplayName("GET /maquinas deve retornar a lista de máquinas e 200")
    void listarMaquinas() throws Exception {
        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome").value("Máquina CNC 01"))
                .andExpect(jsonPath("$[1].nome").value("Prensa Hidráulica 02"));
    }

    @Test
    @DisplayName("POST /maquinas/cadastro deve cadastrar a máquina e retornar 201")
    void cadastrarMaquina() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Torno Mecânico 03",
                                  "tipo": "Torno",
                                  "setor": "Usinagem",
                                  "status": "em operação"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.nome").value("Torno Mecânico 03"))
                .andExpect(jsonPath("$.tipo").value("Torno"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operação"));

        // Confirma que a máquina aparece na listagem
        mockMvc.perform(get("/maquinas")).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("POST /maquinas/cadastro com dados inválidos deve retornar 400")
    void cadastrarMaquinaInvalida() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"tipo\":\"CNC\",\"setor\":\"Usinagem\",\"status\":\"quebrada\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.status").exists());
    }

    @Test
    @DisplayName("GET /maquinas/{id} deve retornar a máquina e 200")
    void consultarMaquinaPorId() throws Exception {
        mockMvc.perform(get("/maquinas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tipo").value("CNC"));
    }

    @Test
    @DisplayName("GET /maquinas/{id} inexistente deve retornar 404")
    void maquinaInexistente() throws Exception {
        mockMvc.perform(get("/maquinas/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    @DisplayName("PUT /maquinas/{id} deve alterar a máquina e retornar 200")
    void alterarMaquina() throws Exception {
        mockMvc.perform(put("/maquinas/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Prensa Hidráulica 02",
                                  "tipo": "Prensa",
                                  "setor": "Estamparia",
                                  "status": "em manutenção"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.status").value("em manutenção"));

        mockMvc.perform(get("/maquinas/2"))
                .andExpect(jsonPath("$.status").value("em manutenção"));
    }

    @Test
    @DisplayName("DELETE /maquinas/{id} deve remover a máquina e retornar 204")
    void deletarMaquina() throws Exception {
        mockMvc.perform(delete("/maquinas/2")).andExpect(status().isNoContent());
        mockMvc.perform(get("/maquinas/2")).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------
    // Produção
    // ---------------------------------------------------------------

    @Test
    @DisplayName("GET /producao deve retornar os registros de produção e 200")
    void listarProducao() throws Exception {
        mockMvc.perform(get("/producao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].maquinaId").value(1))
                .andExpect(jsonPath("$[0].horarioAcionamento").value("08:30"));
    }

    @Test
    @DisplayName("POST /producao deve registrar consumo, horário e peças e retornar 201")
    void registrarProducao() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "maquinaId": 2,
                                  "consumoKw": 20.0,
                                  "horarioAcionamento": "07:15",
                                  "pecasProduzidas": 80
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.maquinaId").value(2))
                .andExpect(jsonPath("$.consumoKw").value(20.0))
                .andExpect(jsonPath("$.horarioAcionamento").value("07:15"))
                .andExpect(jsonPath("$.pecasProduzidas").value(80));

        mockMvc.perform(get("/producao")).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("POST /producao para máquina inexistente deve retornar 404")
    void registrarProducaoMaquinaInexistente() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maquinaId\":999,\"consumoKw\":5.0,\"horarioAcionamento\":\"09:00\",\"pecasProduzidas\":10}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /producao com horário inválido deve retornar 400")
    void registrarProducaoInvalida() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maquinaId\":1,\"consumoKw\":-1,\"horarioAcionamento\":\"25:99\",\"pecasProduzidas\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.horarioAcionamento").exists())
                .andExpect(jsonPath("$.campos.consumoKw").exists());
    }

    @Test
    @DisplayName("GET /producao/maquina/{id} deve retornar o histórico com os totais")
    void historicoDaMaquina() throws Exception {
        mockMvc.perform(get("/producao/maquina/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maquina.nome").value("Máquina CNC 01"))
                .andExpect(jsonPath("$.quantidadeRegistros").value(2))
                .andExpect(jsonPath("$.totalConsumoKw").value(22.5))
                .andExpect(jsonPath("$.totalPecasProduzidas").value(270))
                .andExpect(jsonPath("$.registros", hasSize(2)));
    }

    @Test
    @DisplayName("PUT /producao/{id} deve alterar o registro e retornar 200")
    void alterarProducao() throws Exception {
        mockMvc.perform(put("/producao/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maquinaId\":1,\"consumoKw\":15.0,\"horarioAcionamento\":\"09:00\",\"pecasProduzidas\":200}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.pecasProduzidas").value(200));
    }

    @Test
    @DisplayName("DELETE /producao/{id} deve remover o registro e retornar 204")
    void deletarProducao() throws Exception {
        mockMvc.perform(delete("/producao/1")).andExpect(status().isNoContent());
        mockMvc.perform(get("/producao/1")).andExpect(status().isNotFound());
    }
}