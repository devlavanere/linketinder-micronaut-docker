package br.com.linketinder.email.repository

import br.com.linketinder.email.model.DestinatarioCandidato

interface ICandidatoEmailRepository {
    List<DestinatarioCandidato> listarDestinatarios()
}
