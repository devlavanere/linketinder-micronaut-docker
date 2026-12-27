package br.com.linketinder.email.service

interface EmailSender {
    void enviar(String destinatario, String assunto, String corpo)
}
