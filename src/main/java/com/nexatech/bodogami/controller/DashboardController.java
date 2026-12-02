
package com.nexatech.bodogami.controller;

import com.nexatech.bodogami.dto.*;
import com.nexatech.bodogami.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class DashboardController {


    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public DashboardResumoDto buscarResumo() {
        return dashboardService.buscarResumo();
    }

    @GetMapping("/dashboard/faturamento")
    public DashboardFaturamentoDto buscarFaturamento() {
        return dashboardService.buscarFaturamento();
    }

    @GetMapping("/dashboard/alugueis")
    public DashboardAlugueisDto buscarAlugueisAtivos() {
        return dashboardService.buscarAlugueisAtivos();
    }

    @GetMapping("/dashboard/atrasos")
    public DashboardAtrasosDto buscarAtrasos() {
        return dashboardService.buscarAtrasos();
    }

    @GetMapping("/dashboard/inadimplentes")
    public DashboardInadimplentesDto buscarInadimplentes() {
        return dashboardService.buscarInadimplentes();
    }

    @GetMapping("/dashboard/jogos-populares")
    public List<DashboardJogoPopularDto> buscarJogosPopulares() {
        return dashboardService.buscarJogosPopulares();
    }

    @GetMapping("/dashboard/distribuicao-geografica")
    public List<DashboardDistribuicaoGeograficaDto> buscarDistribuicaoGeografica() {
        return dashboardService.buscarDistribuicaoGeografica();
    }

    @GetMapping("/dashboard/proximas-retiradas")
    public List<DashboardProximaRetiradaDto> buscarProximasRetiradas() {
        return dashboardService.buscarProximasRetiradas();
    }

    @GetMapping("/dashboard/manutencoes")
    public List<DashboardManutencaoDto> buscarManutencoes() {
        return dashboardService.buscarManutencoes();
    }
}
