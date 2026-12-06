package com.example.back.config;

import com.example.back.enums.PrioridadeAtendimento;
import com.example.back.enums.TipoQuarto;
import com.example.back.model.atendimento.AtendimentoEmergencia;
import com.example.back.model.atendimento.ConsultaEspecializada;
import com.example.back.model.atendimento.ConsultaRotina;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.model.internacao.Internacao;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Cirurgiao;
import com.example.back.model.profissional.MedicoClinicoGeral;
import com.example.back.model.profissional.MedicoEspecialista;
import com.example.back.model.quarto.Quarto;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.PacienteRepository;
import com.example.back.repository.ProfissionalRepository;
import com.example.back.repository.QuartoRepository;
import com.example.back.service.AtendimentoService;
import com.example.back.service.InternacaoService;
import com.example.back.service.PacienteService;
import com.example.back.service.ProfissionalService;
import com.example.back.service.QuartoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class CarregadorDadosExemplo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CarregadorDadosExemplo.class);

    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final QuartoRepository quartoRepository;
    private final PacienteService pacienteService;
    private final ProfissionalService profissionalService;
    private final QuartoService quartoService;
    private final AtendimentoService atendimentoService;
    private final AtendimentoRepository atendimentoRepository;
    private final InternacaoService internacaoService;

    public CarregadorDadosExemplo(PacienteRepository pacienteRepository,
            ProfissionalRepository profissionalRepository,
            QuartoRepository quartoRepository,
            PacienteService pacienteService,
            ProfissionalService profissionalService,
            QuartoService quartoService,
            AtendimentoService atendimentoService,
            AtendimentoRepository atendimentoRepository,
            InternacaoService internacaoService) {
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.quartoRepository = quartoRepository;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
        this.quartoService = quartoService;
        this.atendimentoService = atendimentoService;
        this.atendimentoRepository = atendimentoRepository;
        this.internacaoService = internacaoService;
    }

    @Override
    public void run(String... args) {
        if (!bancoVazio()) {
            return;
        }

        try {
            carregar();
            log.info("Banco vazio: dados de exemplo carregados.");
        } catch (RuntimeException e) {
            log.warn("Não foi possível carregar os dados de exemplo: {}", e.getMessage());
        }
    }

    boolean bancoVazio() {
        return pacienteRepository.count() == 0
                && profissionalRepository.count() == 0
                && quartoRepository.count() == 0;
    }

    private void carregar() {
        LocalDate hoje = LocalDate.now();

        Paciente ana = pacienteService.salvar(new Paciente("Ana Beatriz Souza", "123.456.789-00",
                LocalDate.of(1986, 3, 14), "(31) 99876-5432",
                "Rua das Acácias, 120 - Funcionários, Belo Horizonte - MG", "ana.souza@email.com"));
        Paciente carlos = pacienteService.salvar(new Paciente("Carlos Eduardo Lima", "234.567.890-11",
                LocalDate.of(1972, 8, 2), "(31) 98765-4321",
                "Av. Amazonas, 450 - Centro, Belo Horizonte - MG", "carlos.lima@email.com"));
        Paciente mariana = pacienteService.salvar(new Paciente("Mariana Oliveira", "345.678.901-22",
                LocalDate.of(1995, 11, 21), "(31) 97654-3210",
                "Rua Minas Gerais, 87 - Centro, Contagem - MG", "mariana.o@email.com"));
        Paciente joaoPedro = pacienteService.salvar(new Paciente("João Pedro Almeida", "456.789.012-33",
                LocalDate.of(1988, 5, 9), "(31) 96543-2109",
                "Rua da Bahia, 300 - Lourdes, Belo Horizonte - MG", "joao.almeida@email.com"));
        Paciente fernanda = pacienteService.salvar(new Paciente("Fernanda Costa", "567.890.123-44",
                LocalDate.of(1991, 1, 30), "(31) 95432-1098",
                "Rua Goiás, 55 - Betim - MG", "fernanda.costa@email.com"));

        MedicoClinicoGeral paula = (MedicoClinicoGeral) profissionalService.salvar(
                new MedicoClinicoGeral("Dra. Paula Andrade", "CRM-MG 39871", "(31) 99722-3344",
                        "paula.andrade@clinicavida.com"));
        MedicoEspecialista ricardo = (MedicoEspecialista) profissionalService.salvar(
                new MedicoEspecialista("Dr. Ricardo Menezes", "CRM-MG 48213", "(31) 99811-2233",
                        "ricardo.menezes@clinicavida.com", "Cardiologia"));
        profissionalService.salvar(new MedicoEspecialista("Dra. Lúcia Prado", "CRM-MG 52044",
                "(31) 99633-4455", "lucia.prado@clinicavida.com", "Dermatologia"));
        Cirurgiao henrique = (Cirurgiao) profissionalService.salvar(
                new Cirurgiao("Dr. Henrique Tavares", "CRM-MG 41567", "(31) 99544-5566",
                        "henrique.tavares@clinicavida.com", "Geral"));
        Cirurgiao bruno = (Cirurgiao) profissionalService.salvar(
                new Cirurgiao("Dr. Bruno Teixeira", "CRM-MG 57702", "(31) 99366-7788",
                        "bruno.teixeira@clinicavida.com", "Ortopédica"));

        Quarto q101 = quartoService.salvar(new Quarto("101", "1", 2, TipoQuarto.ENFERMARIA));
        Quarto q102 = quartoService.salvar(new Quarto("102", "1", 2, TipoQuarto.ENFERMARIA));
        quartoService.salvar(new Quarto("103", "1", 1, TipoQuarto.APARTAMENTO));
        quartoService.salvar(new Quarto("201", "2", 3, TipoQuarto.ENFERMARIA));
        Quarto q301 = quartoService.salvar(new Quarto("301", "3", 1, TipoQuarto.UTI));

        atendimentoService.salvar(new ConsultaRotina(hoje.plusDays(1), LocalTime.of(9, 0), fernanda, paula,
                null, "Check-up anual"));
        atendimentoService.salvar(new ConsultaEspecializada(hoje.plusDays(2), LocalTime.of(10, 30), mariana,
                ricardo, "Levar exames anteriores", "Retorno cardiológico", "Cardiologia"));

        ConsultaRotina concluida = new ConsultaRotina(hoje.minusDays(5), LocalTime.of(14, 0), mariana, paula,
                "Paciente em recuperação", "Avaliação pós-internação");
        concluida.iniciar();
        concluida.concluir("Paciente estável, retorno em 30 dias.");
        atendimentoRepository.save(concluida);

        ConsultaRotina cancelada = new ConsultaRotina(hoje.minusDays(10), LocalTime.of(9, 0), fernanda, paula,
                null, "Exames de rotina");
        cancelada.cancelar();
        atendimentoRepository.save(cancelada);

        atendimentoService.salvar(new AtendimentoEmergencia(hoje, LocalTime.of(8, 15), ana, paula,
                "Dor de cabeça persistente", PrioridadeAtendimento.BAIXA));
        atendimentoService.salvar(new AtendimentoEmergencia(hoje, LocalTime.of(8, 30), carlos, paula,
                "Febre alta há dois dias", PrioridadeAtendimento.ALTA));
        atendimentoService.salvar(new AtendimentoEmergencia(hoje, LocalTime.of(8, 45), joaoPedro, paula,
                "Dor torácica intensa", PrioridadeAtendimento.CRITICA));

        atendimentoService.salvar(new ProcedimentoCirurgico(hoje.plusDays(3), LocalTime.of(8, 0), joaoPedro,
                henrique, null, "Apendicectomia", "Geral", "Jejum de 8 horas", "Sala 1"));
        atendimentoService.salvar(new ProcedimentoCirurgico(hoje.plusDays(4), LocalTime.of(10, 0), fernanda,
                bruno, null, "Artroscopia de joelho", "Ortopédica", "Suspender anticoagulantes", "Sala 2"));

        internacaoService.registrarInternacao(new Internacao(carlos, paula, q101, hoje.minusDays(3),
                hoje.plusDays(4), "Pneumonia em tratamento com antibiótico venoso"));
        internacaoService.registrarInternacao(new Internacao(ana, ricardo, q301, hoje.minusDays(1),
                hoje.plusDays(6), "Arritmia - monitoramento cardíaco"));

        Internacao anterior = internacaoService.registrarInternacao(new Internacao(mariana, paula, q102,
                hoje.minusDays(12), hoje.minusDays(8), "Celulite infecciosa"));
        internacaoService.registrarAlta(anterior.getId(), hoje.minusDays(8));
    }
}
