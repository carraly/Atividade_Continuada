package br.edu.cs.poo.ac.seguro.mediators;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;

public class VeiculoMediator {
    private VeiculoDAO veiculoDAO = new VeiculoDAO();
    private static VeiculoMediator instancia = new VeiculoMediator();

    private VeiculoMediator() {

    }

    public String validarPlaca(String placa) {
        if (StringUtils.ehNuloOuBranco(placa)) {
            return "Placa deve ser informada";
        }
        return null;
    }

    public String validarAno(int ano) {
        if (ano <= 0) {
            return "Ano do ve\u00EDculo deve ser maior que zero";
        }
        return null;
    }

    public String validarVeiculo(Veiculo veiculo) {
        if (veiculo == null) {
            return "Ve\u00EDculo deve ser informado";
        } else if (StringUtils.ehNuloOuBranco(veiculo.getPlaca())) {
            return "Placa deve ser informada";
        } else if (veiculo.getAno() <= 0) {
            return "Ano do ve\u00EDculo deve ser maior que zero";
        } else if (veiculo.getCategoria() == null) {
            return "Categoria do ve\u00EDculo deve ser informada";
        }

        boolean temEmpresa = veiculo.getProprietarioEmpresa() != null;
        boolean temPessoa = veiculo.getProprietarioPessoa() != null;

        if (!temEmpresa && !temPessoa) {
            return "Propriet\u00E1rio do ve\u00EDculo deve ser informado";
        } else if (temEmpresa && temPessoa) {
            return "Apenas um propriet\u00E1rio deve ser informado";
        }
        return null;
    }

    public String incluirVeiculo(Veiculo veiculo) {
        String ret = validarVeiculo(veiculo);

        if (ret != null) {
            return ret;
        } else if (veiculoDAO.buscar(veiculo.getPlaca()) != null) {
            return "Ve\u00EDculo com a placa informada j\u00E1 existente";
        }

        veiculoDAO.incluir(veiculo);
        return null;
    }

    public String alterarVeiculo(Veiculo veiculo) {
        String ret = validarVeiculo(veiculo);

        if (ret != null) {
            return ret;
        } else if (veiculoDAO.buscar(veiculo.getPlaca()) == null) {
            return "Ve\u00EDculo com a placa informada n\u00E3o existente";
        }

        veiculoDAO.alterar(veiculo);
        return null;
    }

    public String excluirVeiculo(String placa) {
        if (veiculoDAO.buscar(placa) == null) {
            return "Ve\u00EDculo com a placa informada n\u00E3o existente";
        }

        veiculoDAO.excluir(placa);
        return null;
    }

    public Veiculo buscarVeiculo(String placa) {
        return veiculoDAO.buscar(placa);
    }

    public List<Veiculo> listarVeiculos() {
        List<Veiculo> lista = new ArrayList<>();
        Serializable[] objetos = veiculoDAO.buscarTodos();

        for (Serializable objeto : objetos) {
            if (objeto instanceof Veiculo) {
                lista.add((Veiculo) objeto);
            }
        }
        return lista;
    }

    public static VeiculoMediator getInstancia() {
        return instancia;
    }
}
