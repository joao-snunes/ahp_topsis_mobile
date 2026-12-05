# Fontes dos dados do catálogo

Origem de cada número do [`remote/catalog.json`](../remote/catalog.json), o JSON que o
app baixa. Coleta feita em **05/12/2026**. Preços mudam todo dia: o valor registrado é o
menor preço mostrado na página de origem naquela data.

URL que o app lê (depois do merge na `main`):
`https://raw.githubusercontent.com/joao-snunes/ahp_topsis_mobile/main/remote/catalog.json`

## Critérios de coleta

| Critério | Fonte | Observação |
| --- | --- | --- |
| Desempenho | [Geekbench Browser](https://browser.geekbench.com/processor-benchmarks), gráfico **Geekbench 7, multi-core** ([Mac](https://browser.geekbench.com/mac-benchmarks), [Android](https://browser.geekbench.com/android-benchmarks), [iOS](https://browser.geekbench.com/ios-benchmarks)) | Mesma régua para todos os produtos da categoria. Média dos resultados enviados por usuários |
| Preço | Buscapé (comparador) ou loja oficial | Menor preço na data da coleta |
| Bateria (notebooks) | Fabricante; quando não há número oficial, teste de Wi-Fi da Notebookcheck ou ficha da loja | A origem varia por produto (ver tabela) |
| Peso | Fabricante ou ficha técnica da loja | Peso do aparelho, sem embalagem |
| Bateria (smartphones) | Fabricante ou ficha técnica | Capacidade em mAh |
| Armazenamento | Configuração escolhida | GB da versão cotada |
| Qualidade de construção / Câmeras | **Nota de referência do grupo** (1 a 10) | Critério subjetivo: o usuário pode ajustar no app. Justificativa abaixo |

## Notebooks

| Produto | Desempenho | Preço (R$) | Bateria (h) | Peso (kg) | Qualidade |
| --- | --- | --- | --- | --- | --- |
| Apple MacBook Air 13" M4 (16/256) | 15035 | 12.999,00 [Buscapé](https://www.buscape.com.br/notebook/macbook-apple-macbook-air-apple-m4-13-16gb-ssd-256-gb-mac-os) | 18, fabricante ([Apple](https://support.apple.com/en-au/122209)) | 1,24 ([Apple](https://support.apple.com/en-au/122209)) | 9 |
| Lenovo ThinkPad E14 Gen 7, Core Ultra 5 226V (16/512) | 8703 | 8.675,04 [Fast Shop](https://site.fastshop.com.br/notebook-lenovo-thinkpad-e14-g7-intel-core-ultra-5-226v-16gb-512gb-ssd-windows-11-pro---21u30026bo-186548/p) | 14,5, teste Wi-Fi ([Notebookcheck](https://www.notebookcheck.net/Lenovo-ThinkPad-E14-Gen-7-review-Lunar-Lake-delivers-longer-battery-life-but-brings-trade-offs.1170838.0.html)) | 1,32 (Fast Shop) | 8 |
| Lenovo IdeaPad Slim 3, Ryzen 7 8840HS (8/512) | 9451 | 4.249,00 [Buscapé](https://www.buscape.com.br/notebook/notebook-lenovo-ideapad-83ty000sbo-15-3-8gb-ssd-512-gb) | 11,5, fabricante ([PSREF](https://psref.lenovo.com/syspool/Sys/PDF/IdeaPad/IdeaPad_Slim_3_15AHP10/IdeaPad_Slim_3_15AHP10_Spec.html), bateria de 50 Wh) | 1,59 (PSREF, 50 Wh/IPS) | 6 |
| VAIO FE16, Ryzen 7 5825U (16/512) | 7255 | 5.579,00 [Buscapé](https://www.buscape.com.br/notebook/notebook-vaio-vjfe69f11x-b0111h-amd-ryzen-7-5825u-16-16gb-ssd-512-gb) | 10, "até 10 h" na ficha da loja ([Casas Bahia](https://www.casasbahia.com.br/notebook-vaio-fe16-amd-ryzen-7-5825u-windows-11-home-16gb-ram-512gb-ssd-16-quot-ips-wuxga-cinza-grafite/p/1572088268)) | 1,85 ([KaBuM](https://kabum.com.br/produto/782020/notebook-vaio-fe16-amd-ryzen-7-5825u-linux-32gb-ram-512gb-ssd-16-ips-wuxga-antirreflexo-cinza-grafite), peso líquido) | 6 |
| ASUS Vivobook Go 15, Ryzen 5 7520U (8/256) | 3773 | 3.449,00 [Buscapé](https://www.buscape.com.br/notebook/notebook-asus-vivobook-go-15-amd-ryzen-5-7520u-8-gb-256-gb-ssd-w11-home-tela-15-6-fhd-mixed-black-e1504fa-nj825w) | 6, estimativa de varejo ([91mobiles](https://www.91mobiles.com/asus-15-e1504fa-nj542ws-amd-quad-core-ryzen-5-16-gb-512-gb-windows-11-laptop-price-in-india-155418?ty=specs)) | 1,63 ([ASUS](https://www.asus.com/ca-en/laptops/for-home/vivobook/vivobook-go-15-oled-e1504f/techspec/)) | 5 |

**Qualidade de construção (nota do grupo):** MacBook Air 9 (corpo de alumínio inteiriço);
ThinkPad E14 8 (tampa em alumínio, linha corporativa, nota 87% na Notebookcheck);
IdeaPad Slim 3 e VAIO FE16 6 (alumínio só em partes, base plástica); Vivobook Go 5
(todo em plástico, linha de entrada).

**Pontos a conferir:** a ASUS não publica autonomia em horas para o Vivobook Go 15, então
o valor de 6 h é uma estimativa de loja. Não sabemos se o IdeaPad 83TY000SBO vem com a
bateria de 50 Wh ou de 60 Wh; usamos a de 50 Wh (11,5 h e 1,59 kg), que é a mais
conservadora. Com a de 60 Wh seriam 14,8 h e 1,63 kg.

## Smartphones

| Produto | Desempenho | Preço (R$) | Câmeras | Bateria (mAh) | Armazenamento (GB) |
| --- | --- | --- | --- | --- | --- |
| Samsung Galaxy S25 (12/256) | 8589 | 3.499,00 [Buscapé](https://www.buscape.com.br/celular/celular-samsung-galaxy-s25-5g-256gb-12-gb) | 8 | 4000 | 256 |
| Apple iPhone 16 (128) | 7615 | 4.776,67 [Buscapé](https://www.buscape.com.br/celular/smartphone-apple-iphone-16-128gb-camera-dupla) | 9 | 3561 ([GSMArena](https://www.gsmarena.com/apple_iphone_16-13317.php); a Apple não divulga mAh) | 128 |
| Samsung Galaxy A56 5G (8/256) | 3695 | 2.935,44 [Buscapé](https://www.buscape.com.br/celular/celular-samsung-galaxy-a56-5g-256gb-8-gb) | 7 | 5000 | 256 |
| Xiaomi POCO X7 Pro (8/256) | 3336 | 2.815,12 [Buscapé](https://www.buscape.com.br/celular/celular-xiaomi-pocophone-poco-x7-pro-5g-256gb-8-gb) | 6 | 6000 ([Xiaomi Brasil](https://www.mi.com/br/product/poco-x7-pro/specs), versão brasileira) | 256 |
| Samsung Galaxy A17 5G (4/128) | 1824 | 949,00 [Buscapé](https://www.buscape.com.br/celular/celular-samsung-galaxy-a17-128gb-4-gb) | 5 | 5000 ([Samsung](https://www.samsung.com/br/smartphones/galaxy-a/galaxy-a17-5g-black-128gb-sm-a176bzkozto)) | 128 |

**Câmeras (nota do grupo):** iPhone 16 9 e Galaxy S25 8 (linhas topo, com teleobjetiva
no S25 e vídeo de referência no iPhone); Galaxy A56 7 (intermediário com OIS);
POCO X7 Pro 6 (sensor principal bom, câmeras secundárias fracas); Galaxy A17 5 (entrada).

## Imagens

As fotos (`imageUrl`) são as imagens públicas das páginas de produto do Buscapé e da
Fast Shop. O `iconUrl` de cada categoria usa a foto de um produto da própria categoria.
