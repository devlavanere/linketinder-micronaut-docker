import type { ICompetencia } from '../models';

export interface ICandidatoCompetencia {
    idCompetencia: number;
    nome: string;
    nivel: 'BASICO' | 'MEDIO' | 'AVANCADO';
}

export class CompetenciaApiService {
    private readonly API_URL = 'http://localhost:8082/api/competencias';

    async listar(): Promise<ICompetencia[]> {
        const resposta = await fetch(this.API_URL, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' }
        });
        if (!resposta.ok) {
            const erro = await resposta.json();
            throw new Error(erro.erro || 'Erro ao listar competências.');
        }
        return (await resposta.json()) as ICompetencia[];
    }

    async listarDoCandidato(idCandidato: number): Promise<ICandidatoCompetencia[]> {
        const resposta = await fetch(`${this.API_URL}/candidato/${idCandidato}`, {
            method: 'GET',
            headers: { 'Content-Type': 'application/json' }
        });
        if (!resposta.ok) {
            const erro = await resposta.json();
            throw new Error(erro.erro || 'Erro ao listar competências do candidato.');
        }
        return (await resposta.json()) as ICandidatoCompetencia[];
    }

    async vincularAoCandidato(dados: {
        idCandidato?: number;
        email?: string;
        nome?: string;
        nivel?: 'BASICO' | 'MEDIO' | 'AVANCADO';
        competencias?: string[];
    }): Promise<void> {
        const resposta = await fetch(`${this.API_URL}/candidato`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(dados)
        });
        if (resposta.status !== 201) {
            const erro = await resposta.json();
            throw new Error(erro.erro || 'Erro ao vincular competências.');
        }
    }
}
