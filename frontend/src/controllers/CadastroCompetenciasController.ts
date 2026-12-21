import type { IAuthService } from '../services/interfaces/IAuthService';
import { CompetenciaApiService } from '../services/CompetenciaApiService';

export class CadastroCompetenciasController {
    private authService: IAuthService;
    private competenciaService: CompetenciaApiService;

    constructor(authService: IAuthService, competenciaService: CompetenciaApiService) {
        this.authService = authService;
        this.competenciaService = competenciaService;
    }

    async iniciar() {
        const sessao = this.authService.getCurrentUser();
        if (!sessao || sessao.tipo !== 'candidato') {
            alert('Faça cadastro ou login como Candidato para gerenciar suas competências.');
            window.location.href = '/login.html';
            return;
        }

        const saudacao = document.getElementById('saudacao-candidato');
        if (saudacao) {
            saudacao.textContent = `Olá, ${sessao.nome || 'Candidato'}! Informe suas competências e o nível em cada uma antes de explorar as vagas.`;
        }

        const idCandidato = Number(sessao.id);
        await Promise.all([
            this.carregarSugestoes(),
            this.renderizarMinhasCompetencias(idCandidato)
        ]);
        this.configurarFormulario(idCandidato);
    }

    private async carregarSugestoes() {
        const datalist = document.getElementById('lista-competencias-existentes');
        if (!datalist) return;
        try {
            const existentes = await this.competenciaService.listar();
            datalist.innerHTML = '';
            existentes.forEach(c => {
                const option = document.createElement('option');
                option.value = c.nome;
                datalist.appendChild(option);
            });
        } catch (erro) {
            console.error('Erro ao carregar sugestões:', erro);
        }
    }

    private async renderizarMinhasCompetencias(idCandidato: number) {
        const container = document.getElementById('minhas-competencias');
        if (!container) return;
        try {
            const lista = await this.competenciaService.listarDoCandidato(idCandidato);
            container.innerHTML = '';
            if (lista.length === 0) {
                const vazio = document.createElement('span');
                vazio.style.color = '#666';
                vazio.textContent = 'Nenhuma competência adicionada ainda.';
                container.appendChild(vazio);
                return;
            }
            lista.forEach(c => {
                const badge = document.createElement('span');
                badge.style.cssText = 'background: #e9ecef; padding: 6px 12px; border-radius: 14px; font-size: 13px; font-weight: bold;';
                badge.textContent = `${c.nome} `;
                const nivel = document.createElement('small');
                nivel.style.color = '#007bff';
                nivel.textContent = `(${c.nivel})`;
                badge.appendChild(nivel);
                container.appendChild(badge);
            });
        } catch (erro) {
            console.error('Erro ao listar competências do candidato:', erro);
        }
    }

    private configurarFormulario(idCandidato: number) {
        const form = document.getElementById('formCompetenciaNivel') as HTMLFormElement;
        if (!form) return;

        form.addEventListener('submit', async (event) => {
            event.preventDefault();
            const nomeInput = document.getElementById('nomeCompetencia') as HTMLInputElement;
            const nivelSelect = document.getElementById('nivelCompetencia') as HTMLSelectElement;

            const nome = nomeInput.value.trim();
            const nivel = nivelSelect.value as 'BASICO' | 'MEDIO' | 'AVANCADO';
            if (!nome) return;

            try {
                await this.competenciaService.vincularAoCandidato({ idCandidato, nome, nivel });
                nomeInput.value = '';
                await Promise.all([
                    this.carregarSugestoes(),
                    this.renderizarMinhasCompetencias(idCandidato)
                ]);
            } catch (erro) {
                const msg = erro instanceof Error ? erro.message : 'Erro ao salvar competência.';
                alert(`Erro: ${msg}`);
            }
        });
    }
}
