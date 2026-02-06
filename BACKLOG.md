# Criar atributo is_enabled
Esse atributo deve ser útil para bloqueios administrativos (ex: fraude, violação de termos) onde você quer cortar o acesso imediatamente, independentemente de datas ou pagamentos.

# Tipo de comunicação com o gateway de pagamento
Foi considerado que a resposta do gateway de pagamento é síncrona. Se o gateway tiver uma resposta
assíncrona, a arquitetura deve evoluir para mais eventos e filas diferentes para cada
momento (PaymentAuthorized, PaymentCaptured, SubscriptionRenewed, etc.).

# Criar um status para inscrições em débito (PAST_DUE)
Usar um status PAST_DUE para representar contas que tiveram o pagamento recusado trẽs vezes.
Cancelar uma conta já na data de expiração por falhas consecutivas no pagamento me parece uma estratégia drástica.

Imagino que o ideal seria processar o pagamento e, após as três tentativas, marcar a conta como PAST_DUE.

Marcada com esse estado, outra rotina verificaria contas em débito e só as cancela após N dias do vencimento. Isso permitira ao cliente alterar informações de pagamento, ou resolver problemas de gateway de pagamento e similares.


# REDIS para cache
Consultar se uma Subscription está ativa ou cancelada parece ser algo que precisa ser consultado com frequência, ao logar, ao abrir o app, ao pagar, etc. Para não onerar o banco de dados com essa operação, pode-se usar um cache. Identificiar pontos de alteração de status da assinatura para invalidação cache. Desse modo, qualquer endpoint que precise consultar o status da conta, usará o cache ao invés de consultar o banco de dados.


# Débitos técnicos

Adicione uma data de "createAt" à entidade PaymentTransaction.
Isso serve para futuras rotias de limpeza e também para selects de relatórios.
Coloque as mensagens de eventos dentro do pacote de DTO