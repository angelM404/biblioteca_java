package main;

import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

class Livro {
	String titulo;
	boolean emprestado;
	LocalDate dataEmprestimo;

	Livro(String titulo) {
		this.titulo = titulo;
		this.emprestado = false;
		this.dataEmprestimo = null;
	}
}

class Usuario {
	String username;
	String password;
	boolean isAdmin;

	Usuario(String username, String password, boolean isAdmin) {
		this.username = username;
		this.password = password;
		this.isAdmin = isAdmin;
	}

	public boolean autenticar(String user, String pass) {
		return this.username.equals(user) && this.password.equals(pass);
	}
}

public class Main {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		ArrayList<Livro> livros = new ArrayList<>();
		ArrayList<Usuario> usuarios = new ArrayList<>();

		//Adiciona um usuário administrador
		usuarios.add(new Usuario("admin", "admin123", true));
		
		//Adiciona um usuário comum
		usuarios.add(new Usuario("user", "123", false));

		boolean running = true;
		boolean isLoggedIn = false;
		boolean isAdmin = false;
		int prazoEmprestimoDias = 14;

		while (running) {
			System.out.println("\n=== Biblioteca ===");

			//Menu de login
			if (!isLoggedIn) {
				System.out.println("1 - Entrar");
				System.out.println("0 - Sair");
			} else {
				//Menu para usuários comuns
				System.out.println("2 - Listar livros");
				System.out.println("3 - Emprestar livro");
				System.out.println("4 - Devolver livro");
				System.out.println("5 - Verificar atrasos");
				System.out.println("6 - Fazer logout");

				//Opções exclusivas para o administrador
				if (isAdmin) {
					System.out.println("7 - Cadastrar livro (Admin)");
					System.out.println("8 - Gerar Relatórios (Admin)");
				}

				System.out.println("0 - Sair");
			}

			System.out.print("Escolha uma opção: ");
			int opcao = sc.nextInt();
			sc.nextLine();

			//Login
			if (!isLoggedIn) {
				if (opcao == 1) {
					System.out.print("Usuário: ");
					String user = sc.nextLine();
					System.out.print("Senha: ");
					String pass = sc.nextLine();

					for (Usuario u : usuarios) {
						if (u.autenticar(user, pass)) {
							isLoggedIn = true;
							isAdmin = u.isAdmin;
							System.out.println("Login realizado com sucesso! Bem-vindo(a), " + u.username + ".");
							break;
						}
					}
					if (!isLoggedIn) {
						System.out.println("Credenciais inválidas. Tente novamente.");
					}
				} else if (opcao == 0) {
					running = false;
				} else {
					System.out.println("Você precisa fazer login para acessar o menu.");
				}
			} else {
				switch (opcao) {
				case 2 -> {
					System.out.println("\nLista de livros:");
					for (int i = 0; i < livros.size(); i++) {
						Livro l = livros.get(i);
						String status = "";
						if (l.emprestado) {
							LocalDate dataDevolucao = l.dataEmprestimo.plusDays(prazoEmprestimoDias);
							long diasAtraso = ChronoUnit.DAYS.between(dataDevolucao, LocalDate.now());
							if (diasAtraso > 0) {
								status = " (Emprestado - Atrasado: " + diasAtraso + " dias)";
							} else {
								status = " (Emprestado)";
							}
						}
						System.out.println((i + 1) + ". " + l.titulo + status);
					}
				}
				case 3 -> {
					System.out.print("Digite o número do livro para empréstimo: ");
					int num = sc.nextInt() - 1;
					if (num >= 0 && num < livros.size() && !livros.get(num).emprestado) {
						livros.get(num).emprestado = true;
						livros.get(num).dataEmprestimo = LocalDate.now();
						System.out.println("Livro emprestado!");
					} else {
						System.out.println("Número de livro inválido ou livro já emprestado.");
					}
					sc.nextLine();
				}
				case 4 -> {
					System.out.print("Digite o número do livro para devolução: ");
					int num = sc.nextInt() - 1;
					if (num >= 0 && num < livros.size() && livros.get(num).emprestado) {
						livros.get(num).emprestado = false;
						livros.get(num).dataEmprestimo = null;
						System.out.println("Livro devolvido!");
					} else {
						System.out.println("Número de livro inválido ou livro não emprestado.");
					}
					sc.nextLine();
				}
				case 5 -> {
					System.out.println("\n--- Livros Atrasados ---");
					boolean atrasoEncontrado = false;
					LocalDate hoje = LocalDate.now();
					for (Livro livro : livros) {
						if (livro.emprestado) {
							LocalDate dataDevolucaoPrevista = livro.dataEmprestimo.plusDays(prazoEmprestimoDias);
							if (hoje.isAfter(dataDevolucaoPrevista)) {
								long diasAtraso = ChronoUnit.DAYS.between(dataDevolucaoPrevista, hoje);
								System.out.println(
										"O livro '" + livro.titulo + "' está atrasado em " + diasAtraso + " dias.");
								atrasoEncontrado = true;
							}
						}
					}
					if (!atrasoEncontrado) {
						System.out.println("Nenhum livro atrasado no momento.");
					}
				}
				case 6 -> {
					isLoggedIn = false;
					isAdmin = false;
					System.out.println("Logout realizado com sucesso.");
				}
				case 7 -> {
					if (isAdmin) {
						System.out.print("Digite o título do livro: ");
						String titulo = sc.nextLine();
						livros.add(new Livro(titulo));
						System.out.println("Livro cadastrado!");
					} else {
						System.out.println("Acesso negado. Apenas administradores podem cadastrar livros.");
					}
				}
				//Gerar relatórios
				case 8 -> {
					if (isAdmin) {
						System.out.println("\n--- Relatório da Biblioteca ---");
						int totalLivros = livros.size();
						int livrosEmprestados = 0;
						int livrosAtrasados = 0;

						for (Livro livro : livros) {
							if (livro.emprestado) {
								livrosEmprestados++;
								LocalDate dataDevolucaoPrevista = livro.dataEmprestimo.plusDays(prazoEmprestimoDias);
								if (LocalDate.now().isAfter(dataDevolucaoPrevista)) {
									livrosAtrasados++;
								}
							}
						}

						System.out.println("Total de livros cadastrados: " + totalLivros);
						System.out.println("Livros disponíveis: " + (totalLivros - livrosEmprestados));
						System.out.println("Livros emprestados: " + livrosEmprestados);
						System.out.println("Livros atrasados: " + livrosAtrasados);
					} else {
						System.out.println("Acesso negado. Apenas administradores podem gerar relatórios.");
					}
				}
				case 0 -> running = false;
				default -> System.out.println("Opção inválida. Tente novamente.");
				}
			}
		}
		sc.close();
	}
}