# Merge Sort Distribuído

Programação Paralela e Distribuída, 2ª atividade (PUC-Campinas).

Um **Coordenador** (cliente) divide um vetor de inteiros entre **N Trabalhadores** (servidores), cada um rodando em sua própria máquina. Cada Trabalhador ordena sua parte em paralelo, com threads ordenadoras e misturadoras como na atividade 1. Depois o Coordenador pede aos Trabalhadores, em rodadas, a intercalação (mergeamento) das partes até obter o vetor ordenado.

## Estrutura

```
Coordenador/   cliente: entrada do vetor, divisão proporcional, envio, mergeamento e menu
Trabalhador/   servidor: recebe pedidos e ordena/mergeia em paralelo
```

As classes de mensagem (`Comunicado` e subclasses) e o `Parceiro` são **idênticos** nas duas pastas, porque o Java precisa da mesma classe nos dois lados para desserializar os objetos.

## Protocolo

| Coordenador envia     | Trabalhador responde | Conteúdo                                   |
|-----------------------|----------------------|--------------------------------------------|
| `PedidoDeCapacidade`  | `Capacidade`         | threads ordenadoras usadas (processadores − 1) |
| `PedidoDeOrdenacao`   | `OrdenacaoPronta`    | parte do vetor → parte ordenada             |
| `PedidoDeMergeamento` | `MergeamentoPronto`  | dois vetores ordenados → vetor intercalado  |
| `PedidoParaSair`      | (encerra a conexão)  | libera o Trabalhador para outro Coordenador |

`OrdenacaoPronta` e `MergeamentoPronto` herdam de `Resultado`, que contém o vetor resultante.

## Funcionamento

**Trabalhador**
- A `main` inicia a `AceitadoraDeConexao` e espera o comando `DESATIVAR` no teclado.
- A `AceitadoraDeConexao` aceita uma conexão, inicia a `SupervisoraDeConexao` e espera seu fim com `join()`. Assim atende **um Coordenador por vez**.
- A `SupervisoraDeConexao` atende os pedidos até receber `PedidoParaSair`.

**Coordenador**
1. Conecta a cada `host:porta` recebido nos `args` e pergunta a capacidade de cada Trabalhador.
2. Pergunta o tamanho do vetor e se ele será digitado ou gerado aleatoriamente.
3. Divide o vetor em partes **proporcionais à capacidade** de cada Trabalhador (ex.: 4, 8 e 4 threads → 25%, 50% e 25%).
4. Envia as partes ao mesmo tempo (uma `ConversaComTrabalhador` por Trabalhador) e espera todas com `join()`.
5. Mergeia em rodadas: n partes → n/2 → n/4 → … → 1, cada par intercalado por um Trabalhador.
6. Exibe o menu (vetor original, vetor ordenado e tempo da ordenação distribuída). Ao sair, envia `PedidoParaSair` a todos.

## Compilar

Em cada pasta:

```
cd Trabalhador && javac *.java
cd Coordenador && javac *.java
```

## Executar

Em cada máquina servidora (porta padrão 3001):

```
cd Trabalhador
java Trabalhador 3001
```

Na máquina cliente, informando o IP e a porta de cada Trabalhador:

```
cd Coordenador
java Coordenador 192.168.0.10:3001 192.168.0.11:3001 192.168.0.12:3001
```

Para testar numa só máquina, rode vários Trabalhadores em portas diferentes e use `localhost:3001 localhost:3002 ...`.

Para encerrar um Trabalhador, digite `DESATIVAR` no terminal dele.

> Libere a porta no firewall das máquinas servidoras.
