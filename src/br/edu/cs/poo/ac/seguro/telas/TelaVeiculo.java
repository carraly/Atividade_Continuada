package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import br.edu.cs.poo.ac.seguro.entidades.CategoriaVeiculo;
import br.edu.cs.poo.ac.seguro.entidades.Segurado;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoEmpresa;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoPessoa;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.mediators.SeguradoEmpresaMediator;
import br.edu.cs.poo.ac.seguro.mediators.SeguradoPessoaMediator;
import br.edu.cs.poo.ac.seguro.mediators.VeiculoMediator;

public class TelaVeiculo extends JFrame {
    private static final long serialVersionUID = 1L;

    private final VeiculoMediator veiculoMediator = VeiculoMediator.getInstancia();
    private final SeguradoPessoaMediator seguradoPessoaMediator = SeguradoPessoaMediator.getInstancia();
    private final SeguradoEmpresaMediator seguradoEmpresaMediator = SeguradoEmpresaMediator.getInstancia();

    private final JFormattedTextField campoPlaca = GuiUtils.criarCampoMascarado("AAA-####");
    private final JSpinner campoAno = GuiUtils.criarCampoAno(1900, LocalDate.now().getYear() + 1);
    private final JComboBox<CategoriaVeiculo> campoCategoria = new JComboBox<>(CategoriaVeiculo.values());

    private final JRadioButton rbPessoa = new JRadioButton("Pessoa f\u00EDsica");
    private final JRadioButton rbEmpresa = new JRadioButton("Empresa", true);
    private final JComboBox<SeguradoPessoa> comboPessoa = new JComboBox<>();
    private final JComboBox<SeguradoEmpresa> comboEmpresa = new JComboBox<>();

    private final JTable tabela = GuiUtils.criarTabela(
            "Placa", "Ano", "Categoria", "Propriet\u00E1rio");

    public TelaVeiculo() {
        super("Cadastro de Ve\u00EDculo");
        GuiUtils.rendererCategoria(campoCategoria);
        GuiUtils.rendererSeguradoPessoa(comboPessoa);
        GuiUtils.rendererSeguradoEmpresa(comboEmpresa);

        montarTela();
        carregarCombos();
        carregarTabela();
        limparFormulario();
        GuiUtils.configurarTela(this, 1080, 720);
    }

    private void montarTela() {
        setLayout(new BorderLayout());
        add(GuiUtils.criarCabecalho("Ve\u00EDculo",
                "Inclus\u00E3o, consulta, altera\u00E7\u00E3o e exclus\u00E3o de ve\u00EDculos"),
                BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBackground(GuiUtils.COR_FUNDO);
        conteudo.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.add(criarGrupoDados());
        formulario.add(criarPainelBotoes());

        conteudo.add(formulario, BorderLayout.NORTH);
        conteudo.add(GuiUtils.criarPainelTabela("Ve\u00EDculos cadastrados", tabela),
                BorderLayout.CENTER);
        add(conteudo, BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });
    }

    private JPanel criarGrupoDados() {
        JPanel grupo = GuiUtils.criarGrupo("Dados do ve\u00EDculo");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Placa:", campoPlaca);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Ano:", campoAno);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Categoria:", campoCategoria, 3);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Propriet\u00E1rio:", criarPainelTipoProprietario(), 3);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Pessoa f\u00EDsica:", comboPessoa, 3);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Empresa:", comboEmpresa, 3);
        linha++;

        JButton btnAtualizar = GuiUtils.criarBotao("Atualizar cadastros de segurados", GuiUtils.COR_CINZA);
        btnAtualizar.addActionListener(e -> {
            carregarCombos();
            GuiUtils.info(this, "Listas de segurados atualizadas.");
        });
        GuiUtils.adicionarCampo(grupo, 0, linha, "", btnAtualizar, 3);
        return grupo;
    }

    private JPanel criarPainelTipoProprietario() {
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbPessoa);
        grupo.add(rbEmpresa);

        rbPessoa.setFont(GuiUtils.FONTE_CAMPO);
        rbEmpresa.setFont(GuiUtils.FONTE_CAMPO);
        rbPessoa.setOpaque(false);
        rbEmpresa.setOpaque(false);

        rbPessoa.addActionListener(e -> atualizarHabilitacaoProprietario());
        rbEmpresa.addActionListener(e -> atualizarHabilitacaoProprietario());

        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        painel.setOpaque(false);
        painel.add(rbPessoa);
        painel.add(rbEmpresa);
        return painel;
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

    private void carregarCombos() {
        GuiUtils.preencherComboSeguradosPessoa(comboPessoa,
                seguradoPessoaMediator.listarSeguradosPessoa());
        GuiUtils.preencherComboSeguradosEmpresa(comboEmpresa,
                seguradoEmpresaMediator.listarSeguradosEmpresa());
        atualizarHabilitacaoProprietario();
    }

    private void atualizarHabilitacaoProprietario() {
        comboPessoa.setEnabled(rbPessoa.isSelected());
        comboEmpresa.setEnabled(rbEmpresa.isSelected());
    }

    private void carregarTabela() {
        DefaultTableModel modelo = GuiUtils.modelo(tabela);
        modelo.setRowCount(0);

        List<Veiculo> veiculos = veiculoMediator.listarVeiculos();
        for (Veiculo veiculo : veiculos) {
            Segurado proprietario = veiculo.getProprietario();
            String nomeProprietario = "";
            if (proprietario != null) {
                nomeProprietario = proprietario.getNome();
            }

            modelo.addRow(new Object[] {
                GuiUtils.formatarPlaca(veiculo.getPlaca()),
                veiculo.getAno(),
                veiculo.getCategoria() == null ? "" : veiculo.getCategoria().getNome(),
                nomeProprietario
            });
        }
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }

        String placa = GuiUtils.alfanumerico(String.valueOf(tabela.getValueAt(linha, 0)));
        Veiculo veiculo = veiculoMediator.buscarVeiculo(placa);
        if (veiculo != null) {
            preencherFormulario(veiculo);
        }
    }

    private void buscar() {
        String placa = GuiUtils.alfanumerico(campoPlaca.getText());
        if (placa.isEmpty()) {
            GuiUtils.erro(this, "Informe a placa para realizar a busca.");
            return;
        }

        Veiculo veiculo = veiculoMediator.buscarVeiculo(placa);
        if (veiculo == null) {
            GuiUtils.erro(this, "Ve\u00EDculo n\u00E3o encontrado para a placa "
                    + GuiUtils.formatarPlaca(placa) + ".");
            return;
        }
        preencherFormulario(veiculo);
    }

    private void incluir() {
        Veiculo veiculo = criarVeiculoDoFormulario();
        if (veiculo == null) {
            return;
        }

        String retorno = veiculoMediator.incluirVeiculo(veiculo);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Ve\u00EDculo inclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private void alterar() {
        Veiculo veiculo = criarVeiculoDoFormulario();
        if (veiculo == null) {
            return;
        }

        String retorno = veiculoMediator.alterarVeiculo(veiculo);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Ve\u00EDculo alterado com sucesso.");
        carregarTabela();
    }

    private void excluir() {
        String placa = GuiUtils.alfanumerico(campoPlaca.getText());
        if (placa.isEmpty()) {
            GuiUtils.erro(this, "Informe a placa do ve\u00EDculo que deseja excluir.");
            return;
        }

        if (!GuiUtils.confirmar(this, "Deseja realmente excluir o ve\u00EDculo de placa "
                + GuiUtils.formatarPlaca(placa) + "?")) {
            return;
        }

        String retorno = veiculoMediator.excluirVeiculo(placa);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Ve\u00EDculo exclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private Veiculo criarVeiculoDoFormulario() {
        String placa = GuiUtils.alfanumerico(campoPlaca.getText());
        int ano = ((Number) campoAno.getValue()).intValue();
        CategoriaVeiculo categoria = (CategoriaVeiculo) campoCategoria.getSelectedItem();

        Segurado proprietario;
        if (rbPessoa.isSelected()) {
            proprietario = (Segurado) comboPessoa.getSelectedItem();
        } else {
            proprietario = (Segurado) comboEmpresa.getSelectedItem();
        }

        Veiculo veiculo = new Veiculo(placa, ano, proprietario, categoria);
        String erro = veiculoMediator.validarVeiculo(veiculo);

        if (erro != null) {
            GuiUtils.erro(this, erro);
            return null;
        }
        return veiculo;
    }

    private void preencherFormulario(Veiculo veiculo) {
        campoPlaca.setText(GuiUtils.formatarPlaca(veiculo.getPlaca()));
        campoAno.setValue(Integer.valueOf(veiculo.getAno()));
        campoCategoria.setSelectedItem(veiculo.getCategoria());

        Segurado proprietario = veiculo.getProprietario();
        if (proprietario instanceof SeguradoEmpresa) {
            SeguradoEmpresa empresa = (SeguradoEmpresa) proprietario;
            rbEmpresa.setSelected(true);
            GuiUtils.selecionarSeguradoEmpresa(comboEmpresa, empresa.getCnpj());
        } else if (proprietario instanceof SeguradoPessoa) {
            SeguradoPessoa pessoa = (SeguradoPessoa) proprietario;
            rbPessoa.setSelected(true);
            GuiUtils.selecionarSeguradoPessoa(comboPessoa, pessoa.getCpf());
        } else {
            rbEmpresa.setSelected(true);
            comboEmpresa.setSelectedIndex(-1);
            comboPessoa.setSelectedIndex(-1);
        }
        atualizarHabilitacaoProprietario();
    }

    private void limparFormulario() {
        campoPlaca.setText("");
        campoAno.setValue(Integer.valueOf(LocalDate.now().getYear()));
        campoCategoria.setSelectedIndex(0);
        rbEmpresa.setSelected(true);
        carregarCombos();
        tabela.clearSelection();
        campoPlaca.requestFocusInWindow();
    }
}
