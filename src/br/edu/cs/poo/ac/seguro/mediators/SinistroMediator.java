package br.edu.cs.poo.ac.seguro.mediators;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;

public class SinistroMediator {
    private SinistroDAO sinistroDAO = new SinistroDAO();
    private static SinistroMediator instancia = new SinistroMediator();

    private SinistroMediator() {

    }

    public String validarNumero(String numero) {
        if (StringUtils.ehNuloOuBranco(numero)) {
            return "N\u00FAmero do sinistro deve ser informado";
        }
        return null;
    }

    public String validarSinistro(Sinistro sinistro) {
        if (sinistro == null) {
            return "Sinistro deve ser informado";
        }

        String ret = validarNumero(sinistro.getNumero());

        if (ret == null && sinistro.getVeiculo() == null) {
            ret = "Ve\u00EDculo do sinistro deve ser informado";
        }
        if (ret == null && sinistro.getDataHoraSinistro() == null) {
            ret = "Data e hora do sinistro devem ser informadas";
        }
        if (ret == null && sinistro.getDataHoraRegistro() == null) {
            ret = "Data e hora do registro devem ser informadas";
        }
        if (ret == null && StringUtils.ehNuloOuBranco(sinistro.getUsuarioRegistro())) {
            ret = "Usu\u00E1rio do registro deve ser informado";
        }
        if (ret == null && sinistro.getValorSinistro() == null) {
            ret = "Valor do sinistro deve ser informado";
        }
        if (ret == null && sinistro.getValorSinistro().compareTo(BigDecimal.ZERO) < 0) {
            ret = "Valor do sinistro n\u00E3o pode ser negativo";
        }
        if (ret == null && sinistro.getTipo() == null) {
            ret = "Tipo do sinistro deve ser informado";
        }
        if (ret == null && sinistro.getDataHoraSinistro().isAfter(sinistro.getDataHoraRegistro())) {
            ret = "Data e hora do sinistro n\u00E3o pode ser posterior \u00E0 data e hora do registro";
        }
        return ret;
    }

    public String incluirSinistro(Sinistro sinistro) {
        String ret = validarSinistro(sinistro);

        if (ret != null) {
            return ret;
        } else if (sinistroDAO.buscar(sinistro.getNumero()) != null) {
            return "Sinistro com o n\u00FAmero informado j\u00E1 existente";
        }

        sinistroDAO.incluir(sinistro);
        return null;
    }

    public String alterarSinistro(Sinistro sinistro) {
        String ret = validarSinistro(sinistro);

        if (ret != null) {
            return ret;
        } else if (sinistroDAO.buscar(sinistro.getNumero()) == null) {
            return "Sinistro com o n\u00FAmero informado n\u00E3o existente";
        }

        sinistroDAO.alterar(sinistro);
        return null;
    }

    public String excluirSinistro(String numero) {
        if (sinistroDAO.buscar(numero) == null) {
            return "Sinistro com o n\u00FAmero informado n\u00E3o existente";
        }

        sinistroDAO.excluir(numero);
        return null;
    }

    public Sinistro buscarSinistro(String numero) {
        return sinistroDAO.buscar(numero);
    }

    public List<Sinistro> listarSinistros() {
        List<Sinistro> lista = new ArrayList<>();
        Serializable[] objetos = sinistroDAO.buscarTodos();

        for (Serializable objeto : objetos) {
            if (objeto instanceof Sinistro) {
                lista.add((Sinistro) objeto);
            }
        }
        return lista;
    }

    public static SinistroMediator getInstancia() {
        return instancia;
    }
}
