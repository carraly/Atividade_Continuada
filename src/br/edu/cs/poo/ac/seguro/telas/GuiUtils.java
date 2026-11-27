package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;

import br.edu.cs.poo.ac.seguro.entidades.CategoriaVeiculo;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoEmpresa;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoPessoa;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;

final class GuiUtils {
    static final Color COR_PRIMARIA = new Color(0x1F4E79);
    static final Color COR_FUNDO = new Color(0xF4F7FA);
    static final Color COR_AZUL = new Color(0x2E75B6);
    static final Color COR_VERDE = new Color(0x2E7D32);
    static final Color COR_LARANJA = new Color(0xE67E22);
    static final Color COR_VERMELHO = new Color(0xC0392B);
    static final Color COR_CINZA = new Color(0x6C757D);

    static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 22);
    static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONTE_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    static final Font FONTE_CAMPO = new Font("Segoe UI", Font.PLAIN, 13);

    static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final String[] UFS = {
        "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG",
        "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    };

    private GuiUtils() {

    }

    static JPanel criarCabecalho(String titulo, String subtitulo) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(COR_PRIMARIA);
        painel.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FONTE_TITULO);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel(subtitulo);
        lblSubtitulo.setFont(FONTE_SUBTITULO);
        lblSubtitulo.setForeground(new Color(0xD9E2F3));

        painel.add(lblTitulo, BorderLayout.NORTH);
        painel.add(lblSubtitulo, BorderLayout.SOUTH);
        return painel;
    }

    static JPanel criarGrupo(String titulo) {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);

        TitledBorder borda = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xC9D6E3)), titulo);
        borda.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        borda.setTitleColor(COR_PRIMARIA);
        painel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(6, 6, 6, 6), borda));
        return painel;
    }

    static void adicionarCampo(JPanel painel, int coluna, int linha, String rotulo, JComponent campo) {
        adicionarCampo(painel, coluna, linha, rotulo, campo, 1);
    }

    static void adicionarCampo(JPanel painel, int coluna, int linha, String rotulo, JComponent campo,
            int largura) {
        GridBagConstraints cRotulo = new GridBagConstraints();
        cRotulo.gridx = coluna;
        cRotulo.gridy = linha;
        cRotulo.anchor = GridBagConstraints.WEST;
        cRotulo.insets = new Insets(4, 6, 4, 4);

        JLabel label = new JLabel(rotulo);
        label.setFont(FONTE_LABEL);
        label.setForeground(new Color(0x333333));
        painel.add(label, cRotulo);

        GridBagConstraints cCampo = new GridBagConstraints();
        cCampo.gridx = coluna + 1;
        cCampo.gridy = linha;
        cCampo.gridwidth = largura;
        cCampo.weightx = 1.0;
        cCampo.fill = GridBagConstraints.HORIZONTAL;
        cCampo.anchor = GridBagConstraints.WEST;
        cCampo.insets = new Insets(4, 0, 4, 12);
        painel.add(campo, cCampo);
    }

    static JTextField criarCampoTexto(int colunas) {
        JTextField campo = new JTextField(colunas);
        campo.setFont(FONTE_CAMPO);
        return campo;
    }

    static JFormattedTextField criarCampoMascarado(String mascara) {
        try {
            MaskFormatter formato = new MaskFormatter(mascara);
            formato.setPlaceholderCharacter('_');
            formato.setValueContainsLiteralCharacters(false);

            JFormattedTextField campo = new JFormattedTextField(formato);
            campo.setFont(FONTE_CAMPO);
            campo.setColumns(18);
            return campo;
        } catch (ParseException e) {
            throw new IllegalArgumentException("M\u00E1scara inv\u00E1lida: " + mascara, e);
        }
    }

    static JFormattedTextField criarCampoDecimal() {
        NumberFormat formato = NumberFormat.getNumberInstance(BR);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        formato.setGroupingUsed(true);

        JFormattedTextField campo = new JFormattedTextField(formato);
        campo.setFont(FONTE_CAMPO);
        campo.setColumns(15);
        campo.setValue(Double.valueOf(0.0));
        return campo;
    }

    static JSpinner criarCampoData() {
        SpinnerDateModel modelo = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner campo = new JSpinner(modelo);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(campo, "dd/MM/yyyy");
        editor.getTextField().setFont(FONTE_CAMPO);
        campo.setEditor(editor);
        return campo;
    }

    static JSpinner criarCampoDataHora() {
        SpinnerDateModel modelo = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.MINUTE);
        JSpinner campo = new JSpinner(modelo);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(campo, "dd/MM/yyyy HH:mm");
        editor.getTextField().setFont(FONTE_CAMPO);
        campo.setEditor(editor);
        return campo;
    }

    static JSpinner criarCampoAno(int minimo, int maximo) {
        int anoAtual = LocalDate.now().getYear();
        int inicial = Math.max(minimo, Math.min(anoAtual, maximo));

        JSpinner campo = new JSpinner(new SpinnerNumberModel(inicial, minimo, maximo, 1));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(campo, "0");
        editor.getTextField().setFont(FONTE_CAMPO);
        campo.setEditor(editor);
        return campo;
    }

    static JComboBox<String> criarComboUf() {
        JComboBox<String> combo = new JComboBox<>(UFS);
        combo.setFont(FONTE_CAMPO);
        combo.setSelectedItem("PE");
        return combo;
    }

    static JComboBox<String> criarComboPais() {
        JComboBox<String> combo = new JComboBox<>(new String[] {
            "Brasil", "Argentina", "Chile", "Col\u00F4mbia", "Estados Unidos", "Portugal", "Uruguai", "Outro"
        });
        combo.setEditable(true);
        combo.setFont(FONTE_CAMPO);
        combo.setSelectedItem("Brasil");
        return combo;
    }

    static JButton criarBotao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botao.setForeground(Color.WHITE);
        botao.setBackground(cor);
        botao.setOpaque(true);
        botao.setContentAreaFilled(true);
        botao.setFocusPainted(false);
        botao.setBorder(new EmptyBorder(8, 16, 8, 16));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return botao;
    }

    static JPanel criarPainelBotoes(JButton... botoes) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        painel.setOpaque(false);
        for (JButton botao : botoes) {
            painel.add(botao);
        }
        return painel;
    }

    static JTable criarTabela(String... colunas) {
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(modelo);
        tabela.setFont(FONTE_CAMPO);
        tabela.setRowHeight(28);
        tabela.getTableHeader().setFont(FONTE_LABEL);
        tabela.getTableHeader().setBackground(new Color(0xE8EEF7));
        tabela.setSelectionBackground(new Color(0xCFE2F3));
        tabela.setSelectionForeground(Color.BLACK);
        tabela.setGridColor(new Color(0xE1E8F0));
        tabela.setShowVerticalLines(false);
        tabela.setAutoCreateRowSorter(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return tabela;
    }

    static DefaultTableModel modelo(JTable tabela) {
        return (DefaultTableModel) tabela.getModel();
    }

    static JPanel criarPainelTabela(String titulo, JTable tabela) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);

        TitledBorder borda = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xC9D6E3)), titulo);
        borda.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        borda.setTitleColor(COR_PRIMARIA);
        painel.setBorder(BorderFactory.createCompoundBorder(new EmptyBorder(6, 6, 6, 6), borda));

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(Color.WHITE);
        painel.add(scroll, BorderLayout.CENTER);
        return painel;
    }

    static void configurarTela(JFrame frame, int largura, int altura) {
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setSize(largura, altura);
        frame.setMinimumSize(new Dimension(980, 660));
        frame.setLocationRelativeTo(null);
    }

    static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Aten\u00E7\u00E3o", JOptionPane.WARNING_MESSAGE);
    }

    static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Informa\u00E7\u00E3o", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirma\u00E7\u00E3o",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    static String texto(JTextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    static String textoOuNulo(JTextField campo) {
        String valor = texto(campo);
        return valor.isEmpty() ? null : valor;
    }

    static String digitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    static String alfanumerico(String valor) {
        return valor == null ? "" : valor.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    static String lerComboTexto(JComboBox<String> combo) {
        Object item = combo.isEditable() ? combo.getEditor().getItem() : combo.getSelectedItem();
        if (item == null) {
            return null;
        }
        String valor = item.toString().trim();
        return valor.isEmpty() ? null : valor;
    }

    static LocalDate lerData(JSpinner campo) {
        Object valor = campo.getValue();
        if (!(valor instanceof Date)) {
            return null;
        }
        return ((Date) valor).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    static void definirData(JSpinner campo, LocalDate data) {
        if (data == null) {
            return;
        }
        Date valor = Date.from(data.atStartOfDay(ZoneId.systemDefault()).toInstant());
        campo.setValue(valor);
    }

    static LocalDateTime lerDataHora(JSpinner campo) {
        Object valor = campo.getValue();
        if (!(valor instanceof Date)) {
            return null;
        }
        return ((Date) valor).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    static void definirDataHora(JSpinner campo, LocalDateTime dataHora) {
        if (dataHora == null) {
            return;
        }
        Date valor = Date.from(dataHora.atZone(ZoneId.systemDefault()).toInstant());
        campo.setValue(valor);
    }

    static BigDecimal lerBigDecimal(JFormattedTextField campo) {
        try {
            campo.commitEdit();
        } catch (ParseException e) {
            // Mantem o ultimo valor valido do campo.
        }

        Object valor = campo.getValue();
        if (valor == null) {
            return BigDecimal.ZERO;
        } else if (valor instanceof BigDecimal) {
            return (BigDecimal) valor;
        } else if (valor instanceof Number) {
            return new BigDecimal(valor.toString());
        }

        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(texto.replace(".", "").replace(",", "."));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    static void definirBigDecimal(JFormattedTextField campo, BigDecimal valor) {
        campo.setValue(valor == null ? null : valor);
    }

    static double lerDouble(JFormattedTextField campo) {
        return lerBigDecimal(campo).doubleValue();
    }

    static void definirDouble(JFormattedTextField campo, double valor) {
        campo.setValue(Double.valueOf(valor));
    }

    static String formatarCpf(String cpf) {
        String digitos = digitos(cpf);
        if (digitos.length() != 11) {
            return digitos;
        }
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }

    static String formatarCnpj(String cnpj) {
        String digitos = digitos(cnpj);
        if (digitos.length() != 14) {
            return digitos;
        }
        return digitos.substring(0, 2) + "." + digitos.substring(2, 5) + "."
                + digitos.substring(5, 8) + "/" + digitos.substring(8, 12) + "-"
                + digitos.substring(12);
    }

    static String formatarCep(String cep) {
        String digitos = digitos(cep);
        if (digitos.length() != 8) {
            return digitos;
        }
        return digitos.substring(0, 5) + "-" + digitos.substring(5);
    }

    static String formatarPlaca(String placa) {
        String valor = alfanumerico(placa);
        if (valor.length() == 7) {
            return valor.substring(0, 3) + "-" + valor.substring(3);
        }
        return valor;
    }

    static String formatarData(LocalDate data) {
        return data == null ? "" : FORMATO_DATA.format(data);
    }

    static String formatarDataHora(LocalDateTime dataHora) {
        return dataHora == null ? "" : FORMATO_DATA_HORA.format(dataHora);
    }

    static String formatarMoeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(BR).format(valor == null ? BigDecimal.ZERO : valor);
    }

    static String formatarNumero(double valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(BR);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return formato.format(valor);
    }

    static void rendererCategoria(JComboBox<CategoriaVeiculo> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CategoriaVeiculo) {
                    setText(((CategoriaVeiculo) value).getNome());
                }
                return this;
            }
        });
    }

    static void rendererTipoSinistro(JComboBox<TipoSinistro> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TipoSinistro) {
                    setText(((TipoSinistro) value).getNome());
                }
                return this;
            }
        });
    }

    static void rendererSeguradoPessoa(JComboBox<SeguradoPessoa> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SeguradoPessoa) {
                    SeguradoPessoa segurado = (SeguradoPessoa) value;
                    setText(segurado.getNome() + " - CPF " + formatarCpf(segurado.getCpf()));
                } else {
                    setText("Selecione um segurado pessoa...");
                }
                return this;
            }
        });
    }

    static void rendererSeguradoEmpresa(JComboBox<SeguradoEmpresa> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SeguradoEmpresa) {
                    SeguradoEmpresa segurado = (SeguradoEmpresa) value;
                    setText(segurado.getNome() + " - CNPJ " + formatarCnpj(segurado.getCnpj()));
                } else {
                    setText("Selecione um segurado empresa...");
                }
                return this;
            }
        });
    }

    static void rendererVeiculo(JComboBox<Veiculo> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Veiculo) {
                    Veiculo veiculo = (Veiculo) value;
                    String categoria = veiculo.getCategoria() == null ? ""
                            : " - " + veiculo.getCategoria().getNome();
                    setText(formatarPlaca(veiculo.getPlaca()) + " - " + veiculo.getAno() + categoria);
                } else {
                    setText("Selecione um ve\u00EDculo...");
                }
                return this;
            }
        });
    }

    static void preencherComboSeguradosPessoa(JComboBox<SeguradoPessoa> combo,
            List<SeguradoPessoa> segurados) {
        DefaultComboBoxModel<SeguradoPessoa> modelo = new DefaultComboBoxModel<>();
        for (SeguradoPessoa segurado : segurados) {
            modelo.addElement(segurado);
        }
        combo.setModel(modelo);
        combo.setSelectedIndex(-1);
    }

    static void preencherComboSeguradosEmpresa(JComboBox<SeguradoEmpresa> combo,
            List<SeguradoEmpresa> segurados) {
        DefaultComboBoxModel<SeguradoEmpresa> modelo = new DefaultComboBoxModel<>();
        for (SeguradoEmpresa segurado : segurados) {
            modelo.addElement(segurado);
        }
        combo.setModel(modelo);
        combo.setSelectedIndex(-1);
    }

    static void preencherComboVeiculos(JComboBox<Veiculo> combo, List<Veiculo> veiculos) {
        DefaultComboBoxModel<Veiculo> modelo = new DefaultComboBoxModel<>();
        for (Veiculo veiculo : veiculos) {
            modelo.addElement(veiculo);
        }
        combo.setModel(modelo);
        combo.setSelectedIndex(-1);
    }

    static void selecionarSeguradoPessoa(JComboBox<SeguradoPessoa> combo, String cpf) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            SeguradoPessoa segurado = combo.getItemAt(i);
            if (segurado != null && segurado.getCpf() != null && segurado.getCpf().equals(cpf)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(-1);
    }

    static void selecionarSeguradoEmpresa(JComboBox<SeguradoEmpresa> combo, String cnpj) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            SeguradoEmpresa segurado = combo.getItemAt(i);
            if (segurado != null && segurado.getCnpj() != null && segurado.getCnpj().equals(cnpj)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(-1);
    }

    static void selecionarVeiculo(JComboBox<Veiculo> combo, String placa) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Veiculo veiculo = combo.getItemAt(i);
            if (veiculo != null && veiculo.getPlaca() != null && veiculo.getPlaca().equals(placa)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(-1);
    }
}
