# Executar o projeto

Basta subir as dependências com "docker-compose up -d" e executar o projeto principal.

## "Cancelar" sem desativar

Esse controle é feito por uma "flag" auto_renew na assinatura. Quando uma assinatura é cancelada, essa flag é
marcada como false. Na execução das rotinas de cobrança, essa assinatura não será considerada, mas permanece  
com status de ATIVA.


## Cenários de teste considerados

* Gateway de pagamento com delay (entre 200 e 500ms)
* Gateway de pagamento ‘offline’ por algum tempo (uma manhã)
* Recusa de pagamento N vezes para gerar cancelamento da assinatura