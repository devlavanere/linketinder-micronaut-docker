import { defineConfig } from 'vite';
import { fileURLToPath } from 'node:url';

const page = (file) => fileURLToPath(new URL(file, import.meta.url));

export default defineConfig({
    build: {
        rollupOptions: {
            input: {
                index: page('./index.html'),
                login: page('./login.html'),
                cadastroCandidato: page('./cadastro-candidato.html'),
                cadastroCompetencias: page('./cadastro-competencias.html'),
                cadastroEmpresa: page('./cadastro-empresa.html'),
                cadastroRecrutador: page('./cadastro-recrutador.html'),
                dashboard: page('./dashboard.html'),
                vagas: page('./vagas.html'),
            },
        },
    },
});
