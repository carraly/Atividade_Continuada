package br.edu.cs.poo.ac.seguro.mediators;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Registro;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;

public class SinistroMediator {
    private SinistroDAO daoSinistro = new SinistroDAO();
    private static SinistroMediator instancia = new SinistroMediator();
    private VeiculoDAO daoVeiculo = new VeiculoDAO();
    private ApoliceDAO daoApolice = new ApoliceDAO();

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

    public String incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual)
            throws ExcecaoValidacaoDados {

        ExcecaoValidacaoDados excecao = new ExcecaoValidacaoDados();
        List<String> msgs = excecao.getMensagens();

        if (dados == null) {
            msgs.add("Dados do sinistro devem ser informados");
            throw excecao;
        }

        if (dados.getDataHoraSinistro() == null) {
            msgs.add("Data/hora do sinistro deve ser informada");
        } else if (!dados.getDataHoraSinistro().isBefore(dataHoraAtual)) {
            msgs.add("Data/hora do sinistro deve ser menor que a data/hora atual");
        }

        Veiculo veiculo = null;
        if (StringUtils.ehNuloOuBranco(dados.getPlaca())) {
            msgs.add("Placa do Ve\u00EDculo deve ser informada");
        } else {
            veiculo = daoVeiculo.buscar(dados.getPlaca());
            if (veiculo == null) {
                msgs.add("Ve\u00EDculo n\u00E3o cadastrado");
            }
        }

        if (StringUtils.ehNuloOuBranco(dados.getUsuarioRegistro())) {
            msgs.add("Usu\u00E1rio do registro de sinistro deve ser informado");
        }

        if (dados.getValorSinistro() <= 0) {
            msgs.add("Valor do sinistro deve ser maior que zero");
        }

        TipoSinistro tipo = TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro());
        if (tipo == null) {
            msgs.add("C\u00F3digo do tipo de sinistro inv\u00E1lido");
        }

        if (!msgs.isEmpty()) {
            throw excecao;
        }

        Apolice apolice = null;
        for (Registro registro : daoApolice.buscarTodos()) {
            Apolice ap = (Apolice) registro;
            if (ap.getVeiculo() != null
                    && dados.getPlaca().equals(ap.getVeiculo().getPlaca())
                    && ap.getDataInicioVigencia() != null
                    && !dados.getDataHoraSinistro()
                            .isBefore(ap.getDataInicioVigencia().atStartOfDay())
                    && dados.getDataHoraSinistro()
                            .isBefore(ap.getDataInicioVigencia().plusYears(1).atStartOfDay())) {
                apolice = ap;
                break;
            }
        }

        if (apolice == null) {
            msgs.add("N\u00E3o existe ap\u00F3lice vigente para o ve\u00EDculo");
            throw excecao;
        }

        if (apolice.getValorMaximoSegurado() != null
                && new BigDecimal(dados.getValorSinistro())
                        .compareTo(apolice.getValorMaximoSegurado()) > 0) {
            msgs.add("Valor do sinistro n\u00E3o pode ultrapassar o valor m\u00E1ximo "
                    + "segurado constante na ap\u00F3lice");
            throw excecao;
        }

        int sequencial = 1;
        List<Sinistro> doMesmoNumero = new ArrayList<>();
        for (Registro registro : daoSinistro.buscarTodos()) {
            Sinistro s = (Sinistro) registro;
            if (apolice.getNumero().equals(s.getNumeroApolice())) {
                doMesmoNumero.add(s);
            }
        }
        if (!doMesmoNumero.isEmpty()) {
            Collections.sort(doMesmoNumero, new ComparadorSinistroSequencial());
            sequencial = doMesmoNumero.get(doMesmoNumero.size() - 1).getSequencial() + 1;
        }

        String numero = "S" + apolice.getNumero() + String.format("%03d", sequencial);
        Sinistro sinistro = new Sinistro(numero, veiculo,
                dados.getDataHoraSinistro(), dataHoraAtual,
                dados.getUsuarioRegistro(),
                new BigDecimal(dados.getValorSinistro()), tipo);
        sinistro.setNumeroApolice(apolice.getNumero());
        sinistro.setSequencial(sequencial);
        daoSinistro.incluir(sinistro);
        return numero;
    }

    public String incluirSinistro(Sinistro sinistro) {
        String ret = validarSinistro(sinistro);

        if (ret != null) {
            return ret;
        } else if (daoSinistro.buscar(sinistro.getNumero()) != null) {
            return "Sinistro com o n\u00FAmero informado j\u00E1 existente";
        }

        daoSinistro.incluir(sinistro);
        return null;
    }

    public String alterarSinistro(Sinistro sinistro) {
        String ret = validarSinistro(sinistro);

        if (ret != null) {
            return ret;
        } else if (daoSinistro.buscar(sinistro.getNumero()) == null) {
            return "Sinistro com o n\u00FAmero informado n\u00E3o existente";
        }

        daoSinistro.alterar(sinistro);
        return null;
    }

    public String excluirSinistro(String numero) {
        if (daoSinistro.buscar(numero) == null) {
            return "Sinistro com o n\u00FAmero informado n\u00E3o existente";
        }

        daoSinistro.excluir(numero);
        return null;
    }

    public Sinistro buscarSinistro(String numero) {
        return daoSinistro.buscar(numero);
    }

    public List<Sinistro> listarSinistros() {
        List<Sinistro> lista = new ArrayList<>();
        Serializable[] objetos = daoSinistro.buscarTodos();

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
