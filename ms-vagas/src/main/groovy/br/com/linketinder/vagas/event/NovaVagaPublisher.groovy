package br.com.linketinder.vagas.event

interface NovaVagaPublisher {
    void publicar(NovaVagaEvent evento)
}
