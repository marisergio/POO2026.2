import classes.*;

import java.sql.*;

Scanner javain = new Scanner(System.in);

void main() {

    var pessoas = new ArrayList<Pessoa>();
    RepositorioPessoa repositorioPessoa = new RepositorioPessoaBD();

    int opcao;

    do {
        menu();
        opcao = javain.nextInt();
        javain.nextLine();
        switch (opcao) {
            case 1:
                System.out.println("cadastrar produto");
                cadastrarProduto();
                break;
            case 2:
                System.out.println("listar produtos");
                String sql = "SELECT id, nome, preco FROM produto";
                var produtos = new ArrayList<Produto>();
                Connection conexao = null;
                PreparedStatement stmt = null;
                ResultSet rs = null;

                try {
                    conexao = ConexaoFactory.getConnection();
                    stmt = conexao.prepareStatement(sql);
                    rs = stmt.executeQuery();

                    while (rs.next()) {
                        Produto p = new Produto(
                                rs.getInt("id"),
                                rs.getString("nome"),
                                rs.getDouble("preco")
                        );
                        produtos.add(p);
                    }
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                } finally {
                    try {
                        if (rs != null) rs.close();
                        if (stmt != null) stmt.close();
                        if (conexao != null) conexao.close();
                    } catch (SQLException e) {
                        System.out.println(e.getMessage());
                    }
                }

                for (Produto p : produtos){
                    System.out.println("Código: "+p.getId());
                    System.out.println("Nome: "+p.getNome());
                    System.out.println("Preco: "+p.getPreco());
                }
                break;
            case 3:
                System.out.println("EXIBIR PRODUTO");
                System.out.println("Digite o nome do produto: ");
                String nomeProdutoExibir = javain.nextLine();
                Produto produtoExibir = buscarProdutoPorNome(nomeProdutoExibir);
                System.out.println("ID  | NOME      |  PRECO" );
                System.out.println(produtoExibir.getId() + " | "+produtoExibir.getNome()+" | "+produtoExibir.getPreco());
                break;
            case 4:
                System.out.println("EDITAR PRODUTO");
                System.out.println("Digite o id do produto: ");
                int idProdutoEditar = javain.nextInt();
                javain.nextLine();

                Produto produtoEditar = buscarProdutoPorId(idProdutoEditar);
                if(produtoEditar!=null) {
                    System.out.println("Digite o novo nome: ");
                    String nomePEditar = javain.nextLine();
                    System.out.println("Digite o novo preco: ");
                    double precoPEditar = javain.nextDouble();
                    javain.nextLine();
                    produtoEditar.setNome(nomePEditar);
                    produtoEditar.setPreco(precoPEditar);
                    atualizarProduto(produtoEditar);
                }else {
                    System.out.println("Produto nao encontrado com essa id: "+idProdutoEditar);
                }
                break;
            case 5:
                System.out.println("EXCLUIR PRODUTO");
                System.out.println("Digite o id do produto: ");
                int idProdutoExcluir = javain.nextInt();
                javain.nextLine();
                deletarProduto(idProdutoExcluir);
                break;
            case 6:
                System.out.println("CADASTRAR CLIENTE");
                Pessoa pessoa = cadastrarCliente();
                repositorioPessoa.salvar(pessoa);
                pessoas.add(pessoa);
                break;
            case 7:
                System.out.println("LISTAR PESSOAS");
                for(Pessoa p : pessoas){
                    p.imprimir();
                }
                break;
            case 8:
                System.out.println("CADASTRAR FUNCIONARIO");
                pessoas.add(cadastrarFuncionario());
                break;
            case 9:
                System.out.println("ESCOLHA A FONTE DE ARMAZENAMENTO");
                System.out.println("1 - Banco de Dados");
                System.out.println("2 - Arquivo");
                int tipoArmazenamento = javain.nextInt();
                javain.nextLine();
                if (tipoArmazenamento == 1){
                    repositorioPessoa = new RepositorioPessoaBD();
                }else {
                    repositorioPessoa = new RepositorioPessoaArquivo();
                }
                pessoas.add(cadastrarFuncionario());
                break;
            case 0:
                System.out.println("sair");
                break;
            default:
                System.out.println("opcao invalida");
        }
    }while (opcao!=0);
}

public void menu(){
    System.out.println("MENU");
    System.out.println("1 - Cadastrar produtos");
    System.out.println("2 - Listar produtos");
    System.out.println("3 - Exibir Produto");
    System.out.println("4 - Editar Produto");
    System.out.println("5 - Excluir Produto");
    System.out.println("6 - Cadastrar cliente");
    System.out.println("7 - Listar Pessoas");
    System.out.println("8 - Cadastrar Funcionario");
    System.out.println("9 - Escolha o mecanismo de armazenamento");
    System.out.println("0 - SAIR");
}

public void cadastrarProduto(){
    System.out.println("Digite o nome: ");
    String nome = javain.nextLine();
    System.out.println("Digite o preco: ");
    double preco = javain.nextDouble();
    javain.nextLine();


    Connection conexao = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;
    Produto produto = null;

    try {
        conexao = ConexaoFactory.getConnection();
        String sql = "insert into produto(nome,preco) values(?, ?)";
        stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        stmt.setString(1, nome);
        stmt.setDouble(2, preco);
        stmt.executeUpdate();
        rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            produto = new Produto(rs.getInt(1), nome, preco);
        }
    }catch (SQLException e){
        System.out.println(e.getMessage());
    }
}

// 3. BUSCAR POR ID (Read)
public Produto buscarProdutoPorId(int id) {
    String sql = "SELECT id, nome, preco FROM produto WHERE id = ?";
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;

    try {
        conn = ConexaoFactory.getConnection();
        stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        rs = stmt.executeQuery();

        if (rs.next()) {
            return new Produto(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getDouble("preco")
            );
        }
    } catch (SQLException e) {
        System.out.println("Erro ao buscar pessoa: " + e.getMessage());
    } finally {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Erro ao fechar recursos: " + e.getMessage());
        }
    }
    return null;
}

public Produto buscarProdutoPorNome(String nome) {
    nome = "%"+nome+"%";
    String sql = "SELECT id, nome, preco FROM produto WHERE nome like ?";
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;

    try {
        conn = ConexaoFactory.getConnection();
        stmt = conn.prepareStatement(sql);
        stmt.setString(1, nome);
        rs = stmt.executeQuery();

        if (rs.next()) {
            return new Produto(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getDouble("preco")
            );
        }
    } catch (SQLException e) {
        System.out.println("Erro ao buscar pessoa: " + e.getMessage());
    } finally {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Erro ao fechar recursos: " + e.getMessage());
        }
    }
    return null;
}

public void atualizarProduto(Produto produto) {
    String sql = "UPDATE produto SET nome = ?, preco = ? WHERE id = ?";
    Connection conn = null;
    PreparedStatement stmt = null;

    try {
        conn = ConexaoFactory.getConnection();
        stmt = conn.prepareStatement(sql);

        stmt.setString(1, produto.getNome());
        stmt.setDouble(2, produto.getPreco());
        stmt.setInt(3, produto.getId());
        stmt.executeUpdate();
    } catch (SQLException e) {
        System.out.println("Erro ao atualizar pessoa: " + e.getMessage());
    } finally {
        try {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Erro ao fechar recursos: " + e.getMessage());
        }
    }
}

// 5. DELETAR (Delete)
public void deletarProduto(int id) {
    String sql = "DELETE FROM produto WHERE id = ?";
    Connection conn = null;
    PreparedStatement stmt = null;

    try {
        conn = ConexaoFactory.getConnection();
        stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        stmt.executeUpdate();
    } catch (SQLException e) {
        System.out.println("Erro ao deletar pessoa: " + e.getMessage());
    } finally {
        try {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Erro ao fechar recursos: " + e.getMessage());
        }
    }
}

public Cliente cadastrarCliente(){
    System.out.println("Digite o nome: ");
    String nome = javain.nextLine();
    System.out.println("Digite o E-mail: ");
    String email = javain.nextLine();
    System.out.println("Digite o Telefone ");
    String telefone = javain.nextLine();
    System.out.println("Digite o CPF ");
    String cpf = javain.nextLine();
    return new Cliente(cpf, nome, email, telefone);

}

public Funcionario cadastrarFuncionario(){
    System.out.println("Digite o nome: ");
    String nome = javain.nextLine();
    System.out.println("Digite o E-mail: ");
    String email = javain.nextLine();
    System.out.println("Digite o Telefone ");
    String telefone = javain.nextLine();
    System.out.println("Digite o Cargo ");
    String cargo = javain.nextLine();
    return new Funcionario(nome, email, telefone, cargo);

}



