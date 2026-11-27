package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.mediators.SinistroMediator;
import br.edu.cs.poo.ac.seguro.mediators.VeiculoMediator;

public class TelaSinistro extends JFrame {
    private static final long serialVersionUID = 1L;

    private final SinistroMediator sinistroMediator = SinistroMediator.getInstancia();
    private final VeiculoMediator veiculoMediator = VeiculoMediator.getInstancia();

    private final JFormattedTextField campoNumero = GuiUtils.criarCampoMascarado("########");
    private final JComboBox<Veiculo> comboVeiculo = new JComboBox<>();
    private final JSpinner campoDataHoraSinistro = GuiUtils.criarCampoDataHora();
    private final JSpinner campoDataHoraRegistro = GuiUtils.criarCampoDataHora();
    private final JTextField campoUsuarioRegistro = GuiUtils.criarCampoTexto(22);
    private final JFormattedTextField campoValorSinistro = GuiUtils.criarCampoDecimal();
    private final JComboBox<TipoSinistro> campoTipo = new JComboBox<>(TipoSinistro.values());

    private final JTable tabela = GuiUtils.criarTabela(
            "N\u00FAmero", "Ve\u00EDculo", "Data/hora do sinistro", "Tipo", "Valor", "Usu\u00E1rio");

    public TelaSinistro() {
        super("Cadastro de Sinistro");
        GuiUtils.rendererVeiculo(comboVeiculo);
        GuiUtils.rendererTipoSinistro(campoTipo);

        montarTela();
        carregarVeiculos();
        carregarTabela();
        limparFormulario();
        GuiUtils.configurarTela(this, 1140, 700);
    }

    private void montarTela() {
        setLayout(new BorderLayout());
        add(GuiUtils.criarCabecalho("Sinistro",
                "Inclus\u00E3o, consulta, altera\u00E7\u00E3o e exclus\u00E3o de sinistros"),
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
        conteudo.add(GuiUtils.criarPainelTabela("Sinistros cadastrados", tabela),
                BorderLayout.CENTER);
        add(conteudo, BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });
    }

    private JPanel criarGrupoDados() {
        JPanel grupo = GuiUtils.criarGrupo("Dados do sinistro");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "N\u00FAmero:", campoNumero);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Ve\u00EDculo:", comboVeiculo);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Data/hora do sinistro:", campoDataHoraSinistro);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Data/hora do registro:", campoDataHoraRegistro);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Usu\u00E1rio do registro:", campoUsuarioRegistro);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Valor do sinistro:", campoValorSinistro);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Tipo do sinistro:", campoTipo, 3);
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

        List<Sinistro> sinistros = sinistroMediator.listarSinistros();
        for (Sinistro sinistro : sinistros) {
            String veiculo = sinistro.getVeiculo() == null ? ""
                    : GuiUtils.formatarPlaca(sinistro.getVeiculo().getPlaca());
            String tipo = sinistro.getTipo() == null ? "" : sinistro.getTipo().getNome();

            modelo.addRow(new Object[] {
                sinistro.getNumero(),
                veiculo,
                GuiUtils.formatarDataHora(sinistro.getDataHoraSinistro()),
                tipo,
                GuiUtils.formatarMoeda(sinistro.getValorSinistro()),
                sinistro.getUsuarioRegistro()
            });
        }
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }

        String numero = GuiUtils.digitos(String.valueOf(tabela.getValueAt(linha, 0)));
        Sinistro sinistro = sinistroMediator.buscarSinistro(numero);
        if (sinistro != null) {
            preencherFormulario(sinistro);
        }
    }

    private void buscar() {
        String numero = GuiUtils.digitos(campoNumero.getText());
        if (numero.isEmpty()) {
            GuiUtils.erro(this, "Informe o n\u00FAmero do sinistro para realizar a busca.");
            return;
        }

        Sinistro sinistro = sinistroMediator.buscarSinistro(numero);
        if (sinistro == null) {
            GuiUtils.erro(this, "Sinistro n\u00E3o encontrado para o n\u00FAmero " + numero + ".");
            return;
        }
        preencherFormulario(sinistro);
    }

    private void incluir() {
        Sinistro sinistro = criarSinistroDoFormulario();
        if (sinistro == null) {
            return;
        }

        String retorno = sinistroMediator.incluirSinistro(sinistro);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Sinistro inclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private void alterar() {
        Sinistro sinistro = criarSinistroDoFormulario();
        if (sinistro == null) {
            return;
        }

        String retorno = sinistroMediator.alterarSinistro(sinistro);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Sinistro alterado com sucesso.");
        carregarTabela();
    }

    private void excluir() {
        String numero = GuiUtils.digitos(campoNumero.getText());
        if (numero.isEmpty()) {
            GuiUtils.erro(this, "Informe o n\u00FAmero do sinistro que deseja excluir.");
            return;
        }

        if (!GuiUtils.confirmar(this, "Deseja realmente excluir o sinistro de n\u00FAmero "
                + numero + "?")) {
            return;
        }

        String retorno = sinistroMediator.excluirSinistro(numero);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Sinistro exclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private Sinistro criarSinistroDoFormulario() {
        String numero = GuiUtils.digitos(campoNumero.getText());
        Veiculo veiculo = (Veiculo) comboVeiculo.getSelectedItem();
        LocalDateTime dataHoraSinistro = GuiUtils.lerDataHora(campoDataHoraSinistro);
        LocalDateTime dataHoraRegistro = GuiUtils.lerDataHora(campoDataHoraRegistro);
        String usuario = GuiUtils.texto(campoUsuarioRegistro);
        BigDecimal valor = GuiUtils.lerBigDecimal(campoValorSinistro);
        TipoSinistro tipo = (TipoSinistro) campoTipo.getSelectedItem();

        Sinistro sinistro = new Sinistro(veiculo, dataHoraSinistro, dataHoraRegistro, usuario, valor, tipo);
        sinistro.setNumero(numero);

        String erro = sinistroMediator.validarSinistro(sinistro);
        if (erro != null) {
            GuiUtils.erro(this, erro);
            return null;
        }
        return sinistro;
    }

    private void preencherFormulario(Sinistro sinistro) {
        campoNumero.setText(sinistro.getNumero());
        if (sinistro.getVeiculo() != null) {
            GuiUtils.selecionarVeiculo(comboVeiculo, sinistro.getVeiculo().getPlaca());
        } else {
            comboVeiculo.setSelectedIndex(-1);
        }
        GuiUtils.definirDataHora(campoDataHoraSinistro, sinistro.getDataHoraSinistro());
        GuiUtils.definirDataHora(campoDataHoraRegistro, sinistro.getDataHoraRegistro());
        campoUsuarioRegistro.setText(sinistro.getUsuarioRegistro());
        GuiUtils.definirBigDecimal(campoValorSinistro, sinistro.getValorSinistro());
        campoTipo.setSelectedItem(sinistro.getTipo());
    }

    private void limparFormulario() {
        campoNumero.setText("");
        carregarVeiculos();
        GuiUtils.definirDataHora(campoDataHoraSinistro, LocalDateTime.now());
        GuiUtils.definirDataHora(campoDataHoraRegistro, LocalDateTime.now());
        campoUsuarioRegistro.setText("");
        GuiUtils.definirBigDecimal(campoValorSinistro, BigDecimal.ZERO);
        campoTipo.setSelectedIndex(0);
        tabela.clearSelection();
        campoNumero.requestFocusInWindow();
    }
}
