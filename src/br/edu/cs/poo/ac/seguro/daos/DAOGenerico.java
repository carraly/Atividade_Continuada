package br.edu.cs.poo.ac.seguro.daos;

import java.io.Serializable;

import br.edu.cesarschool.next.oo.persistenciaobjetos.CadastroObjetos;
import br.edu.cs.poo.ac.seguro.entidades.Registro;

public abstract class DAOGenerico {
	private CadastroObjetos cadastro;

	public DAOGenerico() {
		cadastro = new CadastroObjetos(getClasseEntidade());
	}

	public abstract Class getClasseEntidade();

	public boolean incluir(Registro registro) {
        if (buscar(registro.getIdUnico()) != null) {
            return false;
        }
        cadastro.incluir(registro, registro.getIdUnico());
        return true;
    }

	public boolean alterar(Registro registro) {
        if (buscar(registro.getIdUnico()) == null) {
            return false;
        }
        cadastro.alterar(registro, registro.getIdUnico());
        return true;
    }

    public boolean excluir(String idUnico) {
        if (buscar(idUnico) == null) {
            return false;
        }
        cadastro.excluir(idUnico);
        return true;
    }

    public Registro buscar(String idUnico) {
        return (Registro) cadastro.buscar(idUnico);
    }

    public Registro[] buscarTodos() {
        Serializable[] objetos = cadastro.buscarTodos();
        Registro[] registros = new Registro[objetos.length];
        for (int i = 0; i < objetos.length; i++) {
            registros[i] = (Registro) objetos[i];
        }
        return registros;
    }
}
