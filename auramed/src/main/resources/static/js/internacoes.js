(function () {
    'use strict';

    var CHAVE_AVISO = 'auramed:aviso-internacoes';

    function agoraLocal() {
        var agora = new Date();
        agora.setSeconds(0, 0);
        return new Date(agora.getTime() - agora.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
    }

    function textoOuNulo(valor) {
        var limpo = (valor || '').trim();
        return limpo === '' ? null : limpo;
    }

    function mostrarErro(elemento, mensagem) {
        if (!elemento) return;
        elemento.textContent = mensagem || '';
        elemento.hidden = !mensagem;
    }

    function ocupado(form, emAndamento) {
        form.querySelectorAll('button[type="submit"]').forEach(function (botao) {
            botao.disabled = emAndamento;
        });
    }

    function enviar(metodo, url, corpo) {
        return fetch(url, {
            method: metodo,
            headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
            body: JSON.stringify(corpo)
        }).then(function (resposta) {
            return resposta.json().catch(function () { return {}; }).then(function (dados) {
                if (!resposta.ok) throw new Error(dados.erro || 'Não foi possível concluir a operação.');
                return dados;
            });
        }, function () {
            throw new Error('Falha de conexão com o servidor.');
        });
    }

    function recarregarComAviso(mensagem) {
        try { sessionStorage.setItem(CHAVE_AVISO, mensagem); } catch (e) { /* sem armazenamento */ }
        window.location.reload();
    }

    function mostrarAvisoPendente() {
        var aviso = document.getElementById('aviso');
        var mensagem = null;
        try {
            mensagem = sessionStorage.getItem(CHAVE_AVISO);
            sessionStorage.removeItem(CHAVE_AVISO);
        } catch (e) { }
        if (aviso && mensagem) {
            aviso.textContent = mensagem;
            aviso.hidden = false;
        }
    }

    mostrarAvisoPendente();

    var botaoAbrir = document.getElementById('abrir-formulario');
    var botaoFechar = document.getElementById('fechar-formulario');
    var painel = document.getElementById('nova-internacao');
    var formulario = document.getElementById('formulario-internacao');

    function abrirPainel() {
        painel.hidden = false;
        botaoAbrir.setAttribute('aria-expanded', 'true');
        if (formulario && !formulario.dataEntrada.value) formulario.dataEntrada.value = agoraLocal();
        var primeiroCampo = painel.querySelector('select, input, textarea, button');
        if (primeiroCampo) primeiroCampo.focus();
    }

    function fecharPainel() {
        painel.hidden = true;
        botaoAbrir.setAttribute('aria-expanded', 'false');
        botaoAbrir.focus();
    }

    if (botaoAbrir && painel) {
        botaoAbrir.addEventListener('click', function () {
            if (painel.hidden) abrirPainel(); else fecharPainel();
        });
    }
    if (botaoFechar && painel) botaoFechar.addEventListener('click', fecharPainel);

    if (formulario) {
        var erroNovaInternacao = formulario.querySelector('.erro-formulario');

        formulario.addEventListener('reset', function () {
            mostrarErro(erroNovaInternacao, null);
            setTimeout(function () { formulario.dataEntrada.value = agoraLocal(); }, 0);
        });

        formulario.addEventListener('submit', function (evento) {
            evento.preventDefault();
            mostrarErro(erroNovaInternacao, null);

            var corpo = {
                pacienteId: Number(formulario.pacienteId.value) || null,
                profissionalId: Number(formulario.profissionalId.value) || null,
                quartoId: Number(formulario.quartoId.value) || null,
                dataEntrada: textoOuNulo(formulario.dataEntrada.value),
                dataPrevistaAlta: textoOuNulo(formulario.dataPrevistaAlta.value),
                observacoes: textoOuNulo(formulario.observacoes.value)
            };

            if (!corpo.pacienteId || !corpo.profissionalId || !corpo.quartoId
                || !corpo.dataEntrada || !corpo.dataPrevistaAlta) {
                mostrarErro(erroNovaInternacao, 'Preencha paciente, profissional, quarto e as datas.');
                return;
            }
            if (corpo.dataPrevistaAlta < corpo.dataEntrada) {
                mostrarErro(erroNovaInternacao, 'A alta prevista não pode ser anterior à entrada.');
                return;
            }

            ocupado(formulario, true);
            enviar('POST', '/internacoes', corpo)
                .then(function (internacao) {
                    recarregarComAviso('Internação de ' + internacao.pacienteNome
                        + ' registrada no quarto ' + internacao.quartoNumero + '.');
                })
                .catch(function (erro) {
                    mostrarErro(erroNovaInternacao, erro.message);
                    ocupado(formulario, false);
                });
        });
    }

    document.querySelectorAll('[data-abrir-alta]').forEach(function (botao) {
        botao.addEventListener('click', function () {
            var form = document.getElementById(botao.getAttribute('aria-controls'));
            if (!form) return;
            var abrir = form.hidden;
            form.hidden = !abrir;
            botao.setAttribute('aria-expanded', abrir ? 'true' : 'false');
            if (abrir) {
                if (!form.dataAlta.value) form.dataAlta.value = agoraLocal();
                form.dataAlta.focus();
            }
        });
    });

    document.querySelectorAll('.formulario--alta').forEach(function (form) {
        var erroAlta = form.querySelector('.erro-formulario');
        var botaoAlta = document.querySelector('[aria-controls="' + form.id + '"]');
        var cartao = form.closest('.internacao');
        var observacaoAtual = cartao ? cartao.querySelector('.internacao__observacoes') : null;

        var cancelar = form.querySelector('[data-cancelar-alta]');
        if (cancelar) {
            cancelar.addEventListener('click', function () {
                form.hidden = true;
                mostrarErro(erroAlta, null);
                if (botaoAlta) {
                    botaoAlta.setAttribute('aria-expanded', 'false');
                    botaoAlta.focus();
                }
            });
        }

        form.addEventListener('submit', function (evento) {
            evento.preventDefault();
            mostrarErro(erroAlta, null);

            var dataAlta = textoOuNulo(form.dataAlta.value);
            if (!dataAlta) {
                mostrarErro(erroAlta, 'Informe a data da alta.');
                return;
            }

            // Campo em branco mantém as observações atuais da internação.
            var observacoes = textoOuNulo(form.observacoes.value);
            if (observacoes === null && observacaoAtual) observacoes = textoOuNulo(observacaoAtual.textContent);

            ocupado(form, true);
            enviar('PATCH', '/internacoes/' + form.dataset.internacao + '/alta', {
                dataAlta: dataAlta,
                observacoes: observacoes
            })
                .then(function (internacao) {
                    recarregarComAviso('Alta registrada para ' + internacao.pacienteNome + '.');
                })
                .catch(function (erro) {
                    mostrarErro(erroAlta, erro.message);
                    ocupado(form, false);
                });
        });
    });

    var filtros = document.querySelectorAll('.filtro[data-filtro]');
    var itens = document.querySelectorAll('.internacao[data-status]');
    var avisoFiltroVazio = document.getElementById('filtro-vazio');

    function aplicarFiltro(filtro) {
        var visiveis = 0;
        itens.forEach(function (item) {
            var mostrar = filtro === 'todas' || item.dataset.status === filtro;
            item.hidden = !mostrar;
            if (mostrar) visiveis++;
        });
        filtros.forEach(function (botao) {
            var ativo = botao.dataset.filtro === filtro;
            botao.classList.toggle('is-active', ativo);
            botao.setAttribute('aria-pressed', ativo ? 'true' : 'false');
        });
        if (avisoFiltroVazio) avisoFiltroVazio.hidden = itens.length === 0 || visiveis > 0;
    }

    filtros.forEach(function (botao) {
        botao.addEventListener('click', function () { aplicarFiltro(botao.dataset.filtro); });
    });

    if (filtros.length) {
        var inicial = document.querySelector('.filtro.is-active[data-filtro]');
        aplicarFiltro(inicial ? inicial.dataset.filtro : 'todas');
    }
})();
