package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.mediators.ApoliceMediator;
import br.edu.cs.poo.ac.seguro.mediators.VeiculoMediator;

public class TelaApolice extends JFrame {
    private static final long serialVersionUID = 1L;

    private final ApoliceMediator apoliceMediator = ApoliceMediator.getInstancia();
    private final VeiculoMediator veiculoMediator = VeiculoMediator.getInstancia();

    private final JFormattedTextField campoNumero = GuiUtils.criarCampoMascarado("########");
    private final JComboBox<Veiculo> comboVeiculo = new JComboBox<>();
    private final JFormattedTextField campoFranquia = GuiUtils.criarCampoDecimal();
    private final JFormattedTextField campoPremio = GuiUtils.criarCampoDecimal();
    private final JFormattedTextField campoMaximoSegurado = GuiUtils.criarCampoDecimal();
    private final JSpinner campoDataInicioVigencia = GuiUtils.criarCampoData();

    private final JTable tabela = GuiUtils.criarTabela(
            "N\u00FAmero", "Ve\u00EDculo", "Franquia", "Pr\u00EAmio", "M\u00E1ximo segurado",
            "In\u00EDcio da vig\u00EAncia");

    public TelaApolice() {
        super("Cadastro de Ap\u00F3lice");
        GuiUtils.rendererVeiculo(comboVeiculo);

        montarTela();
        carregarVeiculos();
        carregarTabela();
        limparFormulario();
        GuiUtils.configurarTela(this, 1080, 680);
    }

    private void montarTela() {
        setLayout(new BorderLayout());
        add(GuiUtils.criarCabecalho("Ap\u00F3lice",
                "Inclus\u00E3o, consulta, altera\u00E7\u00E3o e exclus\u00E3o de ap\u00F3lices"),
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
        conteudo.add(GuiUtils.criarPainelTabela("Ap\u00F3lices cadastradas", tabela),
                BorderLayout.CENTER);
        add(conteudo, BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });
    }

    private JPanel criarGrupoDados() {
        JPanel grupo = GuiUtils.criarGrupo("Dados da ap\u00F3lice");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "N\u00FAmero:", campoNumero);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Ve\u00EDculo:", comboVeiculo);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Valor da franquia:", campoFranquia);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Valor do pr\u00EAmio:", campoPremio);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Valor m\u00E1ximo segurado:", campoMaximoSegurado);
        GuiUtils.adicionarCampo(grupo, 2, linha, "In\u00EDcio da vig\u00EAncia:", campoDataInicioVigencia);
        linha++;

        JButton btnAtualizar = GuiUtils.criarBotao("Atualizar lista de ve\u00EDculos", GuiUtils.COR_CINZA);
        btnAtualizar.addActionListener(e -> {
            carregarVeiculos();
            GuiUtils.info(this, "Lista de ve\u00EDculos atualizada.");
        });
        GuiUtils.adicionarCampo(grupo, 0, linha, "", btnAtualizar, 3);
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

    private void carregarVeiculos() {
        GuiUtils.preencherComboVeiculos(comboVeiculo, veiculoMediator.listarVeiculos());
    }

    private void carregarTabela() {
        DefaultTableModel modelo = GuiUtils.modelo(tabela);
        modelo.setRowCount(0);

        List<Apolice> apolices = apoliceMediator.listarApolices();
        for (Apolice apolice : apolices) {
            String veiculo = apolice.getVeiculo() == null ? ""
                    : GuiUtils.formatarPlaca(apolice.getVeiculo().getPlaca());

            modelo.addRow(new Object[] {
                apolice.getNumero(),
                veiculo,
                GuiUtils.formatarMoeda(apolice.getValorFranquia()),
                GuiUtils.formatarMoeda(apolice.getValorPremio()),
                GuiUtils.formatarMoeda(apolice.getValorMaximoSegurado()),
                GuiUtils.formatarData(apolice.getDataInicioVigencia())
            });
        }
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }

        String numero = GuiUtils.digitos(String.valueOf(tabela.getValueAt(linha, 0)));
        Apolice apolice = apoliceMediator.buscarApolice(numero);
        if (apolice != null) {
            preencherFormulario(apolice);
        }
    }

    private void buscar() {
        String numero = GuiUtils.digitos(campoNumero.getText());
        if (numero.isEmpty()) {
            GuiUtils.erro(this, "Informe o n\u00FAmero da ap\u00F3lice para realizar a busca.");
            return;
        }

        Apolice apolice = apoliceMediator.buscarApolice(numero);
        if (apolice == null) {
            GuiUtils.erro(this, "Ap\u00F3lice n\u00E3o encontrada para o n\u00FAmero " + numero + ".");
            return;
        }
        preencherFormulario(apolice);
    }

    private void incluir() {
        Apolice apolice = criarApoliceDoFormulario();
        if (apolice == null) {
            return;
        }

        String retorno = apoliceMediator.incluirApolice(apolice);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Ap\u00F3lice inclu\u00EDda com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private void alterar() {
        Apolice apolice = criarApoliceDoFormulario();
        if (apolice == null) {
            return;
        }

        String retorno = apoliceMediator.alterarApolice(apolice);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Ap\u00F3lice alterada com sucesso.");
        carregarTabela();
    }

    private void excluir() {
        String numero = GuiUtils.digitos(campoNumero.getText());
        if (numero.isEmpty()) {
            GuiUtils.erro(this, "Informe o n\u00FAmero da ap\u00F3lice que deseja excluir.");
            return;
        }

        if (!GuiUtils.confirmar(this, "Deseja realmente excluir a ap\u00F3lice de n\u00FAmero "
                + numero + "?")) {
            return;
        }

        String retorno = apoliceMediator.excluirApolice(numero);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Ap\u00F3lice exclu\u00EDda com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private Apolice criarApoliceDoFormulario() {
        String numero = GuiUtils.digitos(campoNumero.getText());
        Veiculo veiculo = (Veiculo) comboVeiculo.getSelectedItem();
        BigDecimal franquia = GuiUtils.lerBigDecimal(campoFranquia);
        BigDecimal premio = GuiUtils.lerBigDecimal(campoPremio);
        BigDecimal maximoSegurado = GuiUtils.lerBigDecimal(campoMaximoSegurado);
        LocalDate dataInicioVigencia = GuiUtils.lerData(campoDataInicioVigencia);

        Apolice apolice = new Apolice(numero, veiculo, franquia, premio,
                maximoSegurado, dataInicioVigencia);

        String erro = apoliceMediator.validarApolice(apolice);
        if (erro != null) {
            GuiUtils.erro(this, erro);
            return null;
        }
        return apolice;
    }

    private void preencherFormulario(Apolice apolice) {
        campoNumero.setText(apolice.getNumero());
        if (apolice.getVeiculo() != null) {
            GuiUtils.selecionarVeiculo(comboVeiculo, apolice.getVeiculo().getPlaca());
        } else {
            comboVeiculo.setSelectedIndex(-1);
        }
        GuiUtils.definirBigDecimal(campoFranquia, apolice.getValorFranquia());
        GuiUtils.definirBigDecimal(campoPremio, apolice.getValorPremio());
        GuiUtils.definirBigDecimal(campoMaximoSegurado, apolice.getValorMaximoSegurado());
        GuiUtils.definirData(campoDataInicioVigencia, apolice.getDataInicioVigencia());
    }

    private void limparFormulario() {
        campoNumero.setText("");
        carregarVeiculos();
        GuiUtils.definirBigDecimal(campoFranquia, BigDecimal.ZERO);
        GuiUtils.definirBigDecimal(campoPremio, BigDecimal.ZERO);
        GuiUtils.definirBigDecimal(campoMaximoSegurado, BigDecimal.ZERO);
        GuiUtils.definirData(campoDataInicioVigencia, LocalDate.now());
        tabela.clearSelection();
        campoNumero.requestFocusInWindow();
    }
}
