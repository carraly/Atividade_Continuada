package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import br.edu.cs.poo.ac.seguro.entidades.Endereco;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoEmpresa;
import br.edu.cs.poo.ac.seguro.mediators.SeguradoEmpresaMediator;
import br.edu.cs.poo.ac.seguro.mediators.SeguradoMediator;

public class TelaSeguradoEmpresa extends JFrame {
    private static final long serialVersionUID = 1L;

    private final SeguradoEmpresaMediator seguradoEmpresaMediator = SeguradoEmpresaMediator.getInstancia();
    private final SeguradoMediator seguradoMediator = SeguradoMediator.getInstancia();

    private final JFormattedTextField campoCnpj = GuiUtils.criarCampoMascarado("##.###.###/####-##");
    private final JTextField campoNome = GuiUtils.criarCampoTexto(32);
    private final JSpinner campoDataAbertura = GuiUtils.criarCampoData();
    private final JFormattedTextField campoFaturamento = GuiUtils.criarCampoDecimal();
    private final JFormattedTextField campoBonus = GuiUtils.criarCampoDecimal();

    private final JRadioButton rbLocadoraSim = new JRadioButton("Sim");
    private final JRadioButton rbLocadoraNao = new JRadioButton("N\u00E3o", true);

    private final JTextField campoLogradouro = GuiUtils.criarCampoTexto(32);
    private final JFormattedTextField campoCep = GuiUtils.criarCampoMascarado("#####-###");
    private final JTextField campoNumero = GuiUtils.criarCampoTexto(10);
    private final JTextField campoComplemento = GuiUtils.criarCampoTexto(22);
    private final JComboBox<String> campoPais = GuiUtils.criarComboPais();
    private final JComboBox<String> campoUf = GuiUtils.criarComboUf();
    private final JTextField campoCidade = GuiUtils.criarCampoTexto(28);

    private final JTable tabela = GuiUtils.criarTabela(
            "CNPJ", "Nome", "Abertura", "Cidade/UF", "Faturamento", "Locadora");

    public TelaSeguradoEmpresa() {
        super("Cadastro de Segurado Empresa");
        montarTela();
        carregarTabela();
        limparFormulario();
        GuiUtils.configurarTela(this, 1120, 760);
    }

    private void montarTela() {
        setLayout(new BorderLayout());
        add(GuiUtils.criarCabecalho("Segurado Empresa",
                "Inclus\u00E3o, consulta, altera\u00E7\u00E3o e exclus\u00E3o de segurados pessoa jur\u00EDdica"),
                BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBackground(GuiUtils.COR_FUNDO);
        conteudo.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.add(criarGrupoDados());
        formulario.add(criarGrupoEndereco());
        formulario.add(criarPainelBotoes());

        conteudo.add(formulario, BorderLayout.NORTH);
        conteudo.add(GuiUtils.criarPainelTabela("Segurados empresa cadastrados", tabela),
                BorderLayout.CENTER);
        add(conteudo, BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });
    }

    private JPanel criarGrupoDados() {
        JPanel grupo = GuiUtils.criarGrupo("Dados do segurado");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "CNPJ:", campoCnpj);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Nome:", campoNome);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Data de abertura:", campoDataAbertura);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Faturamento:", campoFaturamento);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "B\u00F4nus:", campoBonus);
        GuiUtils.adicionarCampo(grupo, 2, linha, "\u00C9 locadora de ve\u00EDculos?",
                criarPainelLocadora(), 1);
        return grupo;
    }

    private JPanel criarPainelLocadora() {
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbLocadoraSim);
        grupo.add(rbLocadoraNao);

        rbLocadoraSim.setFont(GuiUtils.FONTE_CAMPO);
        rbLocadoraNao.setFont(GuiUtils.FONTE_CAMPO);
        rbLocadoraSim.setOpaque(false);
        rbLocadoraNao.setOpaque(false);

        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        painel.setOpaque(false);
        painel.add(rbLocadoraSim);
        painel.add(rbLocadoraNao);
        return painel;
    }

    private JPanel criarGrupoEndereco() {
        JPanel grupo = GuiUtils.criarGrupo("Endere\u00E7o");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Logradouro:", campoLogradouro, 3);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "CEP:", campoCep);
        GuiUtils.adicionarCampo(grupo, 2, linha, "N\u00FAmero:", campoNumero);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Complemento:", campoComplemento);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Pa\u00EDs:", campoPais);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "UF:", campoUf);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Cidade:", campoCidade);
        return grupo;
    }

    private JPanel criarPainelBotoes() {
        JButton btnBuscar = GuiUtils.criarBotao("Buscar", GuiUtils.COR_AZUL);
        JButton btnIncluir = GuiUtils.criarBotao("Incluir", GuiUtils.COR_VERDE);
        JButton btnAlterar = GuiUtils.criarBotao("Alterar", GuiUtils.COR_LARANJA);
        JButton btnExcluir = GuiUtils.criarBotao("Excluir", GuiUtils.COR_VERMELHO);
        JButton btnLimpar = GuiUtils.criarBotao("Limpar", GuiUtils.COR_CINZA);

        btnBuscar.addActionListener(e -> buscar());
        btnIncluir.addActionListener(e -> incluir());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limparFormulario());

        JPanel painel = GuiUtils.criarPainelBotoes(btnBuscar, btnIncluir, btnAlterar, btnExcluir, btnLimpar);
        painel.setBorder(new EmptyBorder(8, 0, 0, 0));
        painel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        return painel;
    }

    private void carregarTabela() {
        DefaultTableModel modelo = GuiUtils.modelo(tabela);
        modelo.setRowCount(0);

        List<SeguradoEmpresa> segurados = seguradoEmpresaMediator.listarSeguradosEmpresa();
        for (SeguradoEmpresa segurado : segurados) {
            String cidadeUf = "";
            if (segurado.getEndereco() != null) {
                cidadeUf = segurado.getEndereco().getCidade() + "/" + segurado.getEndereco().getEstado();
            }
            modelo.addRow(new Object[] {
                GuiUtils.formatarCnpj(segurado.getCnpj()),
                segurado.getNome(),
                GuiUtils.formatarData(segurado.getDataAbertura()),
                cidadeUf,
                GuiUtils.formatarNumero(segurado.getFaturamento()),
                segurado.getEhLocadoraDeVeiculos() ? "Sim" : "N\u00E3o"
            });
        }
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }

        String cnpj = GuiUtils.digitos(String.valueOf(tabela.getValueAt(linha, 0)));
        SeguradoEmpresa segurado = seguradoEmpresaMediator.buscarSeguradoEmpresa(cnpj);
        if (segurado != null) {
            preencherFormulario(segurado);
        }
    }

    private void buscar() {
        String cnpj = GuiUtils.digitos(campoCnpj.getText());
        if (cnpj.isEmpty()) {
            GuiUtils.erro(this, "Informe o CNPJ para realizar a busca.");
            return;
        }

        SeguradoEmpresa segurado = seguradoEmpresaMediator.buscarSeguradoEmpresa(cnpj);
        if (segurado == null) {
            GuiUtils.erro(this, "Segurado empresa n\u00E3o encontrado para o CNPJ "
                    + GuiUtils.formatarCnpj(cnpj) + ".");
            return;
        }
        preencherFormulario(segurado);
    }

    private void incluir() {
        SeguradoEmpresa segurado = criarSeguradoEmpresaDoFormulario();
        if (segurado == null) {
            return;
        }

        String retorno = seguradoEmpresaMediator.incluirSeguradoEmpresa(segurado);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Segurado empresa inclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private void alterar() {
        SeguradoEmpresa segurado = criarSeguradoEmpresaDoFormulario();
        if (segurado == null) {
            return;
        }

        String retorno = seguradoEmpresaMediator.alterarSeguradoEmpresa(segurado);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Segurado empresa alterado com sucesso.");
        carregarTabela();
    }

    private void excluir() {
        String cnpj = GuiUtils.digitos(campoCnpj.getText());
        if (cnpj.isEmpty()) {
            GuiUtils.erro(this, "Informe o CNPJ do segurado que deseja excluir.");
            return;
        }

        if (!GuiUtils.confirmar(this, "Deseja realmente excluir o segurado empresa de CNPJ "
                + GuiUtils.formatarCnpj(cnpj) + "?")) {
            return;
        }

        String retorno = seguradoEmpresaMediator.excluirSeguradoEmpresa(cnpj);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Segurado empresa exclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private SeguradoEmpresa criarSeguradoEmpresaDoFormulario() {
        String cnpj = GuiUtils.digitos(campoCnpj.getText());
        String nome = GuiUtils.texto(campoNome);
        Endereco endereco = criarEndereco();
        LocalDate dataAbertura = GuiUtils.lerData(campoDataAbertura);
        BigDecimal faturamento = GuiUtils.lerBigDecimal(campoFaturamento);
        BigDecimal bonus = GuiUtils.lerBigDecimal(campoBonus);

        String erro = seguradoMediator.validarNome(nome);
        if (erro == null) {
            erro = seguradoMediator.validarEndereco(endereco);
        }
        if (erro == null) {
            erro = seguradoMediator.validarDataCriacao(dataAbertura);
        }
        if (erro == null) {
            erro = seguradoEmpresaMediator.validarCnpj(cnpj);
        }
        if (erro == null) {
            erro = seguradoEmpresaMediator.validarFaturamento(faturamento.doubleValue());
        }
        if (erro == null && bonus.compareTo(BigDecimal.ZERO) < 0) {
            erro = "B\u00F4nus n\u00E3o pode ser negativo";
        }

        if (erro != null) {
            GuiUtils.erro(this, erro);
            return null;
        }

        return new SeguradoEmpresa(nome, endereco, dataAbertura, bonus, cnpj,
                faturamento.doubleValue(), rbLocadoraSim.isSelected());
    }

    private Endereco criarEndereco() {
        return new Endereco(
                GuiUtils.texto(campoLogradouro),
                GuiUtils.digitos(campoCep.getText()),
                GuiUtils.texto(campoNumero),
                GuiUtils.texto(campoComplemento),
                GuiUtils.lerComboTexto(campoPais),
                (String) campoUf.getSelectedItem(),
                GuiUtils.texto(campoCidade));
    }

    private void preencherFormulario(SeguradoEmpresa segurado) {
        campoCnpj.setText(GuiUtils.formatarCnpj(segurado.getCnpj()));
        campoNome.setText(segurado.getNome());
        GuiUtils.definirData(campoDataAbertura, segurado.getDataAbertura());
        GuiUtils.definirDouble(campoFaturamento, segurado.getFaturamento());
        GuiUtils.definirBigDecimal(campoBonus, segurado.getBonus());
        rbLocadoraSim.setSelected(segurado.getEhLocadoraDeVeiculos());
        rbLocadoraNao.setSelected(!segurado.getEhLocadoraDeVeiculos());

        Endereco endereco = segurado.getEndereco();
        if (endereco != null) {
            campoLogradouro.setText(endereco.getLogradouro());
            campoCep.setText(GuiUtils.formatarCep(endereco.getCep()));
            campoNumero.setText(endereco.getNumero());
            campoComplemento.setText(endereco.getComplemento());
            campoPais.setSelectedItem(endereco.getPais());
            campoUf.setSelectedItem(endereco.getEstado());
            campoCidade.setText(endereco.getCidade());
        }
    }

    private void limparFormulario() {
        campoCnpj.setText("");
        campoNome.setText("");
        GuiUtils.definirData(campoDataAbertura, LocalDate.now());
        GuiUtils.definirBigDecimal(campoFaturamento, BigDecimal.ZERO);
        GuiUtils.definirBigDecimal(campoBonus, BigDecimal.ZERO);
        rbLocadoraNao.setSelected(true);

        campoLogradouro.setText("");
        campoCep.setText("");
        campoNumero.setText("");
        campoComplemento.setText("");
        campoPais.setSelectedItem("Brasil");
        campoUf.setSelectedItem("PE");
        campoCidade.setText("");

        tabela.clearSelection();
        campoCnpj.requestFocusInWindow();
    }
}
