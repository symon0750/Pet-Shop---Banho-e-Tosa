# Pet Shop — Banho e Tosa

**Disciplina:** Análise e Projeto de Sistemas

[Link da atividade]( https://docs.google.com/document/d/1zhT427NNYdlr2pWwrBg7vF6GbaB-6q4t/edit?usp=sharing&ouid=103452248650343185308&rtpof=true&sd=True)  
**Integrantes:**
- Symon Mendes
- Arthur Araújo

## Descrição do projeto

Aplicativo Android para gerenciamento de um pet shop especializado em banho e tosa. O sistema permite cadastrar tutores e seus animais, registrar os serviços solicitados, calcular os valores dos atendimentos, acompanhar as retiradas, realizar pagamentos simulados e consultar os atendimentos registrados.

O sistema considera o porte de cada animal para calcular o preço dos serviços, incluindo banho, tosa, hidratação e pacote completo.

## Interface inicial

![Tela inicial do aplicativo](MediaReadme/telaInicial.jpg)

## Casos de uso
### Descrições típicas entregues pelo SUAP. Documento também no drive.

![Casos de uso](MediaReadme/diagramaCasosDeUso.png)

### 1. Criar conta de atendente

![Cadastro de atendente](MediaReadme/CriarContaAtendente.jpg)

- Permite cadastrar um atendente com nome, e-mail e senha.
- Valida os dados informados e impede o cadastro de e-mails já utilizados.

### 2. Realizar login

![Login de atendente](MediaReadme/fazerLoginAtendente.jpg)

- Autentica o atendente por meio de e-mail e senha.
- Após a validação das credenciais, direciona o usuário à tela inicial.

### 3. Registrar atendimento

![Formulário de recebimento](MediaReadme/registroAtendimento1.jpg)

![Registro do atendimento](MediaReadme/registroAtendimento2.jpg)

- Permite cadastrar os dados do tutor e adicionar um ou mais animais.
- Possibilita selecionar o porte e os serviços desejados para cada animal.
- Calcula os preços individuais e o valor total, aplicando o desconto de 10% previsto no método extra.

### 4. Registrar retirada de animal

![Confirmação da retirada](MediaReadme/confirmarRetirada1.jpg)

![Retirada registrada](MediaReadme/ConfirmarRetirada2.jpg)

- Apresenta os animais que ainda estão no estabelecimento.
- Solicita confirmação antes de registrar a retirada.
- Registra a data e a hora e atualiza a situação do animal.

### 5. Realizar pagamento simulado

![Geração do código PIX](MediaReadme/pagamento1.jpg)

![Confirmação do pagamento](MediaReadme/pagamento2.jpg)

- Apresenta os atendimentos com pagamentos pendentes.
- Gera um código PIX fictício associado ao atendimento selecionado.
- Simula a confirmação do pagamento após uma contagem de cinco segundos.

### 6. Consultar atendimentos

![Atendimentos registrados](MediaReadme/consultarAtendimentos.jpg)

- Apresenta a lista de atendimentos cadastrados.
- Permite consultar informações dos tutores, animais, serviços e valores.
- Exibe a situação dos pagamentos registrados.


## Diagrama de classes

![Diagrama de Classes](MediaReadme/diagramaClasses.png)


## Como executar

- Baixe o apk e instale em seu dispositivo Android. Ou:

1. Abra o projeto em uma IDE compatível com Kotlin e Android.
2. Aguarde a sincronização das dependências.
3. Execute o aplicativo em um emulador ou dispositivo Android.
4. Utilize as telas de cadastro, login e atendimento para testar os fluxos descritos acima.
