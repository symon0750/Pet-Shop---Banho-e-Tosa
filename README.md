# Pet Shop – Banho e Tosa

Aplicativo para gerenciamento de atendimentos de banho e tosa em um pet shop. O sistema permite cadastrar tutores e animais, escolher serviços por pet, considerar o porte do animal e calcular o valor total do atendimento.

**Disciplina:** Análise e Projeto de Sistemas  
**Integrantes:** Samyra e Arthur Araújo

## Visão geral

O aplicativo organiza o fluxo de atendimento do pet shop, desde a criação da conta e o login até o cadastro dos pets, agendamento simulado via PIX e consulta dos atendimentos realizados.

[Tela inicial do aplicativo](Media/Media/telaInicial.jpg)

## Casos de uso

### 1. Criar conta de atendente

- Cadastro de novos atendentes.
- Validação dos dados obrigatórios.

[Tela de criação de conta](Media/Media/CriarContaAtendente.jpg)

### 2. Fazer login de atendente

- Autenticação com usuário e senha.
- Acesso às funções principais do sistema.

[Tela de login do atendente](Media/Media/fazerLoginAtendente.jpg)

### 3. Registrar atendimento

- Cadastro do tutor, animal, porte e serviços.
- Cálculo do valor conforme os dados informados.

[Registro do atendimento](Media/Media/registroAtendimento1.jpg)

[Detalhes do atendimento](Media/Media/registroAtendimento2.jpg)

### 4. Confirmar retirada do animal

- Confirmação de retirada após o atendimento.
- Atualização de status do serviço.

[Confirmação da retirada](Media/Media/confirmarRetirada1.jpg)

[Retirada confirmada](Media/Media/confirmarRetirada2.jpg)

### 5. Realizar pagamento via PIX

- Exibição do valor total do atendimento.
- Simulação da confirmação do pagamento.

[Tela de pagamento PIX](Media/Media/pagamento1.jpg)

[Pagamento confirmado](Media/Media/pagamento2.jpg)

### 6. Consultar atendimentos

- Listagem dos atendimentos cadastrados.
- Consulta das informações e dos valores.

[Consulta de atendimentos](Media/Media/consultarAtendimentos.jpg)

## Serviços e regras principais

- Banho, tosa, hidratação e pacote completo.
- Valor calculado conforme o porte do animal e os serviços escolhidos.
- Aplicação de desconto de 10% por animal, conforme a regra implementada no sistema.

## Estrutura do projeto

O projeto contém as telas do aplicativo, as classes responsáveis pelo cadastro e cálculo dos atendimentos e os recursos visuais utilizados na interface.

## Como executar

1. Abra o projeto em uma IDE compatível com Kotlin e Android.
2. Aguarde a sincronização das dependências.
3. Execute o aplicativo em um emulador ou dispositivo Android.
4. Utilize as telas de cadastro, login e atendimento para testar os fluxos descritos acima.
