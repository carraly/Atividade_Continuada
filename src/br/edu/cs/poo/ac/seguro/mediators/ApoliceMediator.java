package br.edu.cs.poo.ac.seguro.mediators;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;

public class ApoliceMediator {
    private ApoliceDAO apoliceDAO = new ApoliceDAO();
    private static ApoliceMediator instancia = new ApoliceMediator();

    private ApoliceMediator() {

    }

    public String validarNumero(String numero) {
        if (StringUtils.ehNuloOuBranco(numero)) {
            return "N\u00FAmero da ap\u00F3lice deve ser informado";
        }
        return null;
    }

    public String validarValor(String nome, BigDecimal valor) {
        if (valor == null) {
            return "Valor de " + nome + " deve ser informado";
        } else if (valor.compareTo(BigDecimal.ZERO) < 0) {
            return "Valor de " + nome + " n\u00E3o pode ser negativo";
        }
        return null;
    }

    public String validarApolice(Apolice apolice) {
        if (apolice == null) {
            return "Ap\u00F3lice deve ser informada";
        }

        String ret = validarNumero(apolice.getNumero());

        if (ret == null && apolice.getVeiculo() == null) {
            ret = "Ve\u00EDculo da ap\u00F3lice deve ser informado";
        }
        if (ret == null) {
            ret = validarValor("franquia", apolice.getValorFranquia());
        }
        if (ret == null) {
            ret = validarValor("pr\u00EAmio", apolice.getValorPremio());
        }
        if (ret == null) {
            ret = validarValor("m\u00E1ximo segurado", apolice.getValorMaximoSegurado());
        }
        return ret;
    }

    public String incluirApolice(Apolice apolice) {
        String ret = validarApolice(apolice);

        if (ret != null) {
            return ret;
        } else if (apoliceDAO.buscar(apolice.getNumero()) != null) {
            return "Ap\u00F3lice com o n\u00FAmero informado j\u00E1 existente";
        }

        apoliceDAO.incluir(apolice);
        return null;
    }

    public String alterarApolice(Apolice apolice) {
        String ret = validarApolice(apolice);

        if (ret != null) {
            return ret;
        } else if (apoliceDAO.buscar(apolice.getNumero()) == null) {
            return "Ap\u00F3lice com o n\u00FAmero informado n\u00E3o existente";
        }

        apoliceDAO.alterar(apolice);
        return null;
    }

    public String excluirApolice(String numero) {
        if (apoliceDAO.buscar(numero) == null) {
            return "Ap\u00F3lice com o n\u00FAmero informado n\u00E3o existente";
        }

        apoliceDAO.excluir(numero);
        return null;
    }

    public Apolice buscarApolice(String numero) {
        return apoliceDAO.buscar(numero);
    }

    public List<Apolice> listarApolices() {
        List<Apolice> lista = new ArrayList<>();
        Serializable[] objetos = apoliceDAO.buscarTodos();

        for (Serializable objeto : objetos) {
            if (objeto instanceof Apolice) {
                lista.add((Apolice) objeto);
            }
        }
        return lista;
    }

    public static ApoliceMediator getInstancia() {
        return instancia;
    }
}
