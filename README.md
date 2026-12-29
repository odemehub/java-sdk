# ödemehub Java SDK

ödemehub ödeme geçidini kendi uygulamanızdan kullanmak için hazırlanmış Java istemcisi. Kart çekmek, 3D ödeme başlatmak, müşteriyi ödeme sayfasına yollamak (sipariş, ödeme linki, abonelik), kart saklamak, iade ve iptal yapmak, bir kartın taksit seçeneklerini sormak ve banka hesaplarınızın hareketlerini okumak için gereken her şey burada.

İstemci her isteği takımınızın gizli anahtarıyla imzalar, gelen her yanıtın imzasını doğrular. Siz imza, başlık ya da JSON ayrıntılarıyla uğraşmazsınız. İstekler Java'nın kendi `HttpClient`'ıyla gider; tek bağımlılık JSON için Jackson'dır.

Uç noktaların, alanların ve akışların ayrıntılı anlatımı geliştirici dokümantasyonundadır: [dev.odemehub.com](https://dev.odemehub.com/).

## Kurulum

Java 17 ve üzeri gerekir.

Maven:

```xml
<dependency>
    <groupId>com.odemehub</groupId>
    <artifactId>java-sdk</artifactId>
    <version>1.0.11</version>
</dependency>
```

Gradle:

```groovy
implementation 'com.odemehub:java-sdk:1.0.11'
```

## Yapılandırma

Üç bilgiye ihtiyacınız var. Hepsi paneldeki **Entegrasyon** sayfasındadır (menünün en altında): API anahtarı, gizli anahtar ve Çalışma Alanı Kimliğiniz. Ödeme hesaplarınızın token'ları da oradadır.

Entegrasyonu sandbox'ta (`https://sandbox.odemehub.com`) geliştirin; sandbox'ta hesap açın ve bilgileri oradaki panelden alın. Canlıya çıkarken `app.odemehub.com` üzerinde açtığınız hesabın bilgileriyle `baseUrl`'i `https://app.odemehub.com` yapın.

Dönüş adresleri (`callbackUrl`, `successUrl`, `cancelUrl`) canlıda internetten erişilebilen `https` adresleri olmalıdır; sandbox'ta tarayıcınızın ulaşabildiği her `http`/`https` adresi, `localhost` ve `.test` adları da kabul edilir. Görsel adresleri (`Item.image`) `http` ya da `https` olabilir.

```java
import com.odemehub.Client;
import com.odemehub.Options;

Client client = new Client(Options.builder()
    .baseUrl("https://sandbox.odemehub.com")
    .team("4829301756")                                   // Çalışma Alanı Kimliğiniz
    .apiKey(System.getenv("ODEMEHUB_API_KEY"))
    .apiSecret(System.getenv("ODEMEHUB_API_SECRET"))
    .build());
```

Gizli anahtar hiçbir zaman tel üzerinden gitmez; yalnızca imza üretmekte kullanılır. Anahtarları kodun içine yazmayın, ortam değişkeninde tutun. İmza, isteğin atıldığı anı da kapsar: sunucunuzun saati beş dakikadan fazla kaymışsa istekler `AuthenticationException` ile geri çevrilir, saatinizi NTP ile eşitleyin.

Geçit hiçbir yerde veritabanı numarası kullanmaz: ödeme hesabı, işlem, sipariş, ödeme linki, link ödemesi, abonelik, kayıtlı kart, banka hesabı ve banka hareketi her zaman token'ıyla ya da referansıyla adlanır.

İstemci durum tutmaz; uygulama boyunca tek bir nesneyi bütün thread'lerde paylaşabilirsiniz (Spring'de bir `@Bean`). İstek bir dakika içinde yanıt almazsa kesilir; süreyi `Options.builder().timeout(Duration.ofSeconds(30))` ile değiştirebilirsiniz. Vekil sunucu gibi ayarlar için kendi `HttpClient`'ınızı `new Client(options, httpClient)` ile verebilirsiniz.

Her uç için bir metot vardır ve adı uçla aynıdır: `create-order` → `client.createOrder(CreateOrder)`. İstekler `com.odemehub.request` paketindeki değişmez nesnelerdir; alanı çok olanlar builder ile, az olanlar yapıcıyla kurulur. Zorunlu bir alan eksikse `build()` `NullPointerException` fırlatır ve hangi alanın eksik olduğunu söyler. Alanların içeriğini SDK denetlemez, geçit denetler; reddedilen alanlar `ValidationException` ile döner. İsteğe bağlı bir alanı vermezseniz gövdeye hiç yazılmaz. Kart numarası ve güvenlik kodu `toString()` çıktısında `*****` görünür; kart nesnesi yanlışlıkla loglansa da kart bilgisi görünmez.

Yanıtlar `com.odemehub.response` paketindedir ve API'nin JSON'unu iç içe olduğu gibi yansıtır: ödeme yanıtında ödeme `getTransaction()` altında, iadede iade `getRefund()` altında durur. Ödeme uçlarında istek ve yanıt sınıfları aynı adı taşır (`request.SecurePayment` → `response.SecurePayment`); ikisini aynı dosyada kullanırken yanıtı `var` ile karşılamak en rahatıdır.

Sabit değer kümeleri `com.odemehub.enums` paketindeki enum'lardır: `Currency`, `Period`, `OrderStatus`, `SubscriptionStatus`, `LinkPaymentStatus`, `TransactionStatus`, `PaymentStatus`, `SecurityType`, `RefundType`, `CardScheme`, `CardType`, `AmountType`, `CurrencyType`, `TaxMode`, `POSSaleStatus`, `POSPaymentType`, `WebhookEvent`. Her biri geçidin yazdığı değeri `getValue()` ile verir. Geçit bu sürümün tanımadığı yeni bir değer gönderirse SDK çökmez; o alan `null` okunur.

## Uçlar

| Metot | Uç | Yanıt |
| --- | --- | --- |
| `securePayment` | `POST secure-payment` | `SecurePayment` |
| `regularPayment` | `POST regular-payment` | `RegularPayment` |
| `refundPayment` | `POST refund-payment` | `GiveBack` |
| `cancelPayment` | `POST cancel-payment` | `GiveBack` |
| `retrievePayments` | `POST retrieve-payments` | `PaymentList` |
| `retrieveBin` | `POST retrieve-bin` | `Bin` |
| `createOrder` | `POST create-order` | `OrderDetails` |
| `retrieveOrders` | `POST retrieve-orders` | `OrderList` |
| `updateOrder` | `POST update-order/{token}` | `OrderDetails` |
| `createPaymentLink` | `POST create-payment-link` | `PaymentLinkDetails` |
| `retrievePaymentLinks` | `POST retrieve-payment-links` | `PaymentLinkList` |
| `updatePaymentLink` | `POST update-payment-link/{token}` | `PaymentLinkDetails` |
| `retrieveLinkPayments` | `POST retrieve-link-payments` | `LinkPaymentList` |
| `createSubscription` | `POST create-subscription` | `SubscriptionDetails` |
| `retrieveSubscriptions` | `POST retrieve-subscriptions` | `SubscriptionList` |
| `updateSubscription` | `POST update-subscription/{token}` | `SubscriptionDetails` |
| `createSavedCard` | `POST create-saved-card` | `SavedCardDetails` |
| `retrieveSavedCards` | `POST retrieve-saved-cards` | `SavedCardList` |
| `updateSavedCard` | `POST update-saved-card/{token}` | `SavedCardDetails` |
| `deleteSavedCard` | `POST delete-saved-card/{token}` | `DeletedSavedCard` |
| `retrieveBanks` | `POST retrieve-banks` | `BankList` |
| `createBankAccount` | `POST create-bank-account` | `BankAccountDetails` |
| `retrieveBankAccounts` | `POST retrieve-bank-accounts` | `BankAccountList` |
| `updateBankAccount` | `POST update-bank-account/{token}` | `BankAccountDetails` |
| `deleteBankAccount` | `POST delete-bank-account/{token}` | `DeletedBankAccount` |
| `retrieveBankTransactions` | `POST retrieve-bank-transactions` | `BankTransactionList` |
| `createPOSSale` | `POST create-pos-sale` | `POSSaleDetails` |
| `retrievePOSSales` | `POST retrieve-pos-sales` | `POSSaleList` |
| `abandonPOSSale` | `POST abandon-pos-sale/{token}` | `POSSaleDetails` |
| `retrieveProviders` | `POST retrieve-providers` | `ProviderList` |
| `createPaymentProvider` | `POST create-payment-provider` | `PaymentProviderDetails` |
| `retrievePaymentProviders` | `POST retrieve-payment-providers` | `PaymentProviderList` |
| `updatePaymentProvider` | `POST update-payment-provider/{token}` | `PaymentProviderDetails` |
| `deletePaymentProvider` | `POST delete-payment-provider/{token}` | `DeletedPaymentProvider` |
| `createWebhookEndpoint` | `POST create-webhook-endpoint` | `WebhookEndpointDetails` |
| `retrieveWebhookEndpoints` | `POST retrieve-webhook-endpoints` | `WebhookEndpointList` |
| `updateWebhookEndpoint` | `POST update-webhook-endpoint/{token}` | `WebhookEndpointDetails` |
| `deleteWebhookEndpoint` | `POST delete-webhook-endpoint/{token}` | `DeletedWebhookEndpoint` |
| `updateTeam` | `POST update-team` | `TeamDetails` |
| `retrieveCheckoutDesign` | `POST retrieve-checkout-design` | `CheckoutDesignDetails` |
| `updateCheckoutDesign` | `POST update-checkout-design` | `CheckoutDesignDetails` |
| `createLogo` | `POST create-logo` | `LogoDetails` |

`retrieveProviders`'dan `createLogo`'ya kadarki uçlar yalnız bir iş ortağının açtığı çalışma alanlarında çalışır; bkz. [İş ortakları](#iş-ortakları).

Her kaynağa aynı yoldan ulaşılır: `create-*` her çağrıda yeni bir kayıt açar ve yeni token'ını döner (aynı referansla çağırsanız da), `retrieve-*` token'la, sizin referansınızla ya da en fazla yedi günlük bir tarih aralığıyla sorar ve her zaman liste döner (eşleşen yoksa boş liste), `update-*/{token}` yalnızca gönderdiğiniz alanları değiştirir. Sorgu istekleri `byToken(...)`, `byReference(...)`, `between(...)` ya da `latest()` ile kurulur; yanıt her zaman sayfalıdır, sayfa `.page(...)` / `.perPage(...)` ile seçilir (bkz. [Sayfa sayfa sorgulamak](#sayfa-sayfa-sorgulamak)). Bütün uçlar POST'tur. Silinebilen kaynaklar kayıtlı kart ve banka hesabıdır. Link ödemeleri yalnızca sorgulanır: onları ödeyen açar. Banka hesapları ve hareketleri bu kalıbın dışındadır; bkz. [Banka hareketleri](#banka-hareketleri). POS satışında aynı referans ikinci kez çekilmez; bkz. [POS satışları](#pos-satışları).

Referans sizin numaranızdır ve tekil değildir; sipariş, abonelik ve link aynı referansla birden fazla kez açılabilir. Kaydı bundan sonra adlandıran şey token'dır: her `create-*` yanıtındaki token'ı kendi kaydınızda saklayın.

## Müşteri

Müşteri en çok üç parçadan oluşur: sizdeki referansı (`reference`), fatura adresi (`billingAddress`) ve teslimat adresi (`shippingAddress`). Ödeme ve kart saklama müşteriyi `PaymentCustomer` ile alır: yalnızca referans ve fatura adresi. Sipariş ve abonelik `Customer` alır; teslimat adresi yalnızca onda vardır. Adreslerde ad, soyad, e-posta, telefon, adres, ilçe, il ve ülke vardır; şirket adına alışverişte fatura adresine `companyTitle`, `taxNumber` ve `taxOffice` üçü birlikte eklenir.

```java
import com.odemehub.request.Address;
import com.odemehub.request.Customer;
import com.odemehub.request.PaymentCustomer;

Address billingAddress = Address.builder()
    .firstname("Ahmet")
    .lastname("Yılmaz")
    .email("ahmet@ornek.com")
    .phone("05551112233")
    .address("Kızılırmak Mah. Dumlupınar Blv. No:3")
    .district("Çankaya")
    .province("Ankara")
    .country("Türkiye")
    .build();

PaymentCustomer customer = PaymentCustomer.builder()     // ödeme ve kart saklama
    .reference("musteri-88")   // müşterinin sizdeki referansı
    .billingAddress(billingAddress)
    .build();

Customer orderCustomer = Customer.builder()              // sipariş ve abonelik
    .reference("musteri-88")
    .billingAddress(billingAddress)
    .build();
```

- **Ödeme ve kart saklama:** fatura adresinin kişi alanları zorunludur (Türkiye dışında `district` ve her yerde `postalCode` isteğe bağlı; yurt dışında `province` şehirdir, `district` eyalet / bölge); teslimat adresi gönderilmez (`PaymentCustomer` onu taşımaz). Referans, kart saklayan ya da kayıtlı kartla yapılan ödemede ve kart saklamada zorunludur.
- **Varsayılan Ödeyen:** panelde **Ödeme Ayarları → Varsayılan Ödeyen** açıksa fatura adresinin alanlarını eksik bırakabilir, `billingAddress`'i hiç vermeyebilirsiniz; ödemede `customer(...)` da verilmeyebilir (kart saklamada referans yine zorunludur). Eksikler sağlayıcıya varsayılan ödeyenden gider, müşteri kaydına gitmez. SDK bunu denetlemez: ayar kapalıyken eksik adresi geçit `ValidationException` ile reddeder.
- **Sipariş ve abonelik:** elinizde ne varsa onu gönderin; ödeme sayfası eksikleri müşteriye sorar. Teslimat adresi yalnızca kişi alanlarını (posta kodu dahil) alır: `companyTitle`, `taxNumber` ya da `taxOffice` verilmiş bir `shippingAddress` `ValidationException` (422) alır; şirket bilgisi fatura adresinde gönderilir. Abonelikte referans zorunludur; siparişte referans verilmezse ödeyen müşteri listenize yazılmaz.
- **Müşteri listesi:** referans gönderdiğiniz ödeme başarılı olunca geçit müşteriyi o referansla çalışma alanınızın müşteri listesine yazar ya da günceller; başarısız ödeme müşteriye dokunmaz. Referanssız ödeme yine alınır ama müşteri kaydedilmez ve kart saklanamaz. Saklanan kart müşteriye bağlanır; müşterinin son ödeme yaptığı kart varsayılan kartı olur.

## Karttan doğrudan çekim

Müşteriyi bankasına göndermeden çekim yapar. Başarılı yanıt, paranın alındığı anlamına gelir.

```java
import com.odemehub.request.Card;
import com.odemehub.request.RegularPayment;

var payment = client.regularPayment(RegularPayment.builder()
    .reference("SIP-10231")          // işlemin sizdeki referansı, en az bir rakam
    .amount("450.00")
    .installmentNumber(1)
    .ip(request.getRemoteAddr())
    .customer(customer)
    .card(Card.builder()
        .holderName("AHMET YILMAZ")
        .number("5400 3600 0000 0003")      // boşluklu ya da boşluksuz
        .expiryMonth("12")
        .expiryYear("2030")
        .securityCode("000")
        .build())
    .build());

if (payment.getResult().isSuccessful()) {
    payment.getTransaction().getToken();         // iade, iptal ve sorguda bununla adlandırılır
    payment.getTransaction().getStatus();        // TransactionStatus.SUCCESSFUL
    payment.getTransaction().getPaymentStatus(); // PaymentStatus.PAID
}
```

Tutarlar her zaman `String`'dir (`"450.00"`): imzalanıp gönderildiği gibi kalır, yolda yuvarlanmaz. Tutar sıfırdan büyük ve en fazla 10.000.000,00 olabilir; kuruş noktayla ayrılır.

Yanıttaki `getTransaction()` ödemeyi bütünüyle taşır: `getToken()`, `getReference()`, `getStatus()`, `getPaymentStatus()`, `getSecurityType()`, `getAmount()`, `getBaseAmount()`, `getCurrency()`, `getInstallmentNumber()`, `isTest()`, `getCreatedAt()`; `isSuccessful()` ve `isFinished()` kısayolları da vardır. `getCustomer()` ödemenin müşteri kopyasını (`getReference()`, `getBillingAddress()`), `getConversion()` kur çevirisini, `getSavedCard()` saklanan kartı verir.

## 3D ödeme

3D'de çekim iki adımdır: siz ödemeyi başlatırsınız, müşteri bankasına gider, banka sonucu sizin adresinize gönderir.

```java
import com.odemehub.request.SecurePayment;

var payment = client.securePayment(SecurePayment.builder()
    .reference("SIP-10232")
    .amount("450.00")
    .installmentNumber(1)
    .ip(request.getRemoteAddr())
    .callbackUrl("https://magazam.com/odeme/donus")
    .customer(customer)
    .card(card)
    .build());

if (payment.getResult().isSuccessful()) {
    return "redirect:" + payment.getRedirectUrl();   // müşteriyi bankaya gönderin
}
```

Başarılı yanıt **ödeme alındı demek değildir**; yalnızca müşterinin gideceği adres hazır demektir.

Müşteriyi **15 dakika içinde** bu adrese yönlendirin. Sayfası o süre içinde açılmayan ödemenin süresi dolar (`expired`). Süresi dolmuş bağlantıyı açan müşteri doğrudan `callbackUrl` adresinize, `successful=0` ile geri gönderilir; `retrievePayments()` sorgusu da başarısız sonucu ve nedenini döner.

Banka işini bitirince müşteri, tarayıcısı üzerinden `callbackUrl` adresinize döner. O POST (form gövdesi) **sonucu taşımaz**, yalnızca sonucun hazır olduğunu haber verir:

| Alan | Anlamı |
| --- | --- |
| `transaction_token` | ödemenin geçitteki token'ı |
| `reference` | sizin kendi referansınız |
| `successful` | `1` / `0` — yalnızca ipucu, **güvenilmez** |

Sonucu kendi imzalı bağlantınızdan sorun:

```java
import com.odemehub.request.RetrievePayments;

@PostMapping("/odeme/donus")
public String odemeDonus(@RequestParam("transaction_token") String transactionToken) {
    var payments = client.retrievePayments(RetrievePayments.byToken(transactionToken)).getPayments();

    if (!payments.isEmpty() && payments.get(0).isSuccessful()) {
        // siparişi ödendi olarak işaretleyin
    }
    // ...
}
```

Neden böyle: o POST'u bizim sunucumuz değil, müşterinin tarayıcısı gönderir; tarayıcıya imzalayacak bir sır verilemez. `successful` alanına bakıp sipariş kapatmayın — onu herkes gönderebilir; yalnız "başarısız" ipucunda gereksiz sorgudan kaçınmak için kullanın. Geçide sorduğunuz yanıt ise her zaman imzalıdır ve SDK imzayı sizin için doğrular. Çalışma alanınızda olmayan bir token sorarsanız liste boş döner.

Müşteri bankadan sonra sekmeyi kapatırsa tarayıcı `callbackUrl` adresinize hiç dönmez; bunun için panelde `transaction.*` webhook'u tanımlayın (bkz. [Webhook](#webhook)).

## Ödemeyi sorgulamak

Ödemenin token'ı elinizdeyse `RetrievePayments.byToken(...)`, yalnızca kendi referansınız varsa `RetrievePayments.byReference(...)` kullanın; ikincisi o referansla yapılmış **bütün** denemeleri eskiden yeniye döner. Bağlantı koptuğu için yanıtını alamadığınız bir ödemeyi yeniden denemeden önce bununla sorun.

```java
import com.odemehub.request.RetrievePayments;

var attempts = client.retrievePayments(RetrievePayments.byReference("SIP-10232")).getPayments();

// Belli günlerdeki bütün denemeler (reddedilen ve süresi dolanlar dahil), eskiden yeniye.
// Tarihler çalışma alanınızın saat diliminde, en fazla 7 gün; RetrievePayments.latest() son 7 gün.
var payments = client.retrievePayments(RetrievePayments.between("2026-09-26", "2026-10-02"));

for (var attempt : payments.getPayments()) {
    System.out.println(attempt.getReference() + " " + attempt.getStatus() + " " + attempt.getPaymentStatus() + " " + attempt.getErrorMessage());
}
```

Listedeki her deneme (`response.Transaction`) `getToken()`, `getStatus()` (`TransactionStatus`: `STARTED`, `REDIRECTED_TO_SECURE_PAGE`, `RETURNED_FROM_SECURE_PAGE`, `TIMEOUT`, `FAILED`, `EXPIRED`, `SUCCESSFUL`), `getPaymentStatus()` (`PaymentStatus`: `UNPAID`, `PAID`, `CANCELLED`, `REFUNDED`, `PARTIALLY_REFUNDED`), `getSecurityType()`, `getAmount()` / `getBaseAmount()` / `getCurrency()`, `getInstallmentNumber()`, `isTest()`, `getErrorCode()` / `getErrorMessage()`, `getCreatedAt()`, `getCustomer()`, `getConversion()`, kart saklanması istendiyse `getSavedCard()` ve bağlı olduğu `getOrderToken()` / `getPaymentLinkToken()` / `getLinkPaymentToken()` / `getSubscriptionToken()` alanlarını taşır (linkte yapılan ödemede link ve link ödemesi birlikte dolu gelir). Ödeme sayfasında yapılan denemeler de burada görünür. `payments.successful()` geçen denemeleri verir.

### Sayfa sayfa sorgulamak

Bütün sorgular (`retrievePayments`, `retrieveOrders`, `retrieveSubscriptions`, `retrievePaymentLinks`, `retrieveLinkPayments`, `retrieveSavedCards`) ve `retrieveBankTransactions` her zaman sayfalı döner; yanıt yalnızca o sayfanın kayıtlarını taşır ve `getPagination()` sayfanın yerini ve toplam kayıt sayısını (`getTotal()`) söyler. Sayfa `.page(...)` ve `.perPage(...)` ile seçilir: sayfa başına en fazla 250 kayıt; `page` verilip `perPage` verilmezse sayfa 50 kayıttır, ikisi de verilmezse ilk sayfa 250 kayıtla gelir. Yoğun bir çalışma alanında yedi günde binlerce kayıt olabilir; `getPagination().hasMorePages()` doğruysa sonraki sayfaları da isteyin. Sıralama değişmez. `retrieveBankAccounts` sayfasızdır.

```java
var query = RetrievePayments.between("2026-09-26", "2026-10-02").perPage(250);
int page = 1;

while (true) {
    var payments = client.retrievePayments(query.page(page));

    for (var attempt : payments.getPayments()) {
        // ...
    }

    if (!payments.getPagination().hasMorePages()) {
        break;
    }

    page++;
}
```

`page` ve `perPage` sorguyu değiştirmez, yeni bir sorgu döner; aynı sorgudan farklı sayfalar istenebilir. Sınır dışı değerler `ValidationException` (422) alır.

## Kalemler ve gönderim

Sipariş, ödeme linki ve abonelik kalemlerden oluşur. Her kalem kendi adını ve fiyatını taşır; katalogdan hiçbir şey okunmaz. Birim fiyat **KDV dahildir**: %20 KDV'li 120,00'lik bir kalemin 100,00'ü mal, 20,00'si vergidir. Toplamı siz göndermezsiniz; geçit kalemleri toplar ve yanıtta `getSubtotal()`, `getTaxAmount()` ve `getAmount()` olarak döner. İki istisna vardır: tutarı ödeyenin seçtiği ödeme linki kalem almaz (bkz. [Ödeme linki](#ödeme-linki)) ve ödeme sayfasında girilen kupon tutarları düşürür (bkz. aşağıda `getDiscount()`).

```java
import com.odemehub.request.Item;

var items = List.of(
    Item.builder().name("Kahve makinesi").unitAmount("450.00").quantity(1).taxRate("20")
        .reference("KAHVE-MAKINESI")                                     // isteğe bağlı
        .saveAsProduct(true)                                             // ürün listenize de yazılır; referans ister
        .image("https://magazam.com/img/kahve-makinesi.jpg")              // isteğe bağlı
        .build(),
    Item.builder().name("Kahve 500 g").unitAmount("180.00").quantity(2).taxRate("10").build()
);
```

Bir istekte en fazla 100 kalem gönderilir; fazlası `ValidationException` (422) alır. `taxRate` verilmezse kalem vergisizdir. Gönderim yöntemleri istekte gönderilmez: sipariş ya da abonelikte `requiresShipping(true)` verirseniz ödeme sayfası teslimat adresini sorar ve panelinizdeki **Gönderim Yöntemleri** listesinden o adrese gönderenleri sunar; seçilenin ücreti toplama eklenir ve yanıtta `getShippingMethod()` olarak döner.

## Sipariş (ödeme sayfası)

Kart bilgisini hiç görmek istemiyorsanız sipariş açıp müşteriyi geçidin kendi sayfasına yollayabilirsiniz.

```java
import com.odemehub.request.CreateOrder;

var created = client.createOrder(CreateOrder.builder()
    .reference("SIPARIS-10233")
    .successUrl("https://magazam.com/tesekkurler")
    .cancelUrl("https://magazam.com/sepet")
    .items(items)
    .requiresShipping(true)
    .customer(orderCustomer)
    .emailsCustomer(true)             // ödeme tamamlanınca fatura adresindeki e-postaya bilgilendirme gider; verilmezse gitmez
    .build());

var order = created.getOrder();
order.getToken();   // siparişi sonra sorgulamak ve değiştirmek için saklayın

return "redirect:" + order.getCheckoutUrl();
```

**Müşteri kilidi.** `locksCustomer(true)` verilirse ödeme sayfası müşteri bilgisi sormaz; gönderdiğiniz müşteriyi değiştirilemez şekilde gösterir ve ödemeyi onunla alır. Bu durumda fatura adresi eksiksiz olmalıdır; `requiresShipping(true)` ise gönderim adresi de (gönderilmezse fatura adresi kullanılır). Eksik alan varsa geçit `ValidationException` ile reddeder.

**Taksit sınırı.** `maxInstallments(...)` ödeme sayfasında sunulan en fazla taksiti bireysel ve ticari kart için ayrı ayrı sınırlar: her biri 1–12, 1 yalnız tek çekim, `null` o kart tipinde sınır yok. Verilmezse sınır yoktur. Aynı alan `CreateSubscription` / `UpdateSubscription` ve `CreatePaymentLink` / `UpdatePaymentLink` builder'larında da vardır.

```java
import com.odemehub.request.MaxInstallments;

CreateOrder.builder()
    // ...
    .maxInstallments(MaxInstallments.builder().individual(6).commercial(1).build())   // bireysel kartta en fazla 6 taksit, ticari kartta tek çekim
    .build();
```

Değişiklikte (`updateOrder`, `updateSubscription`, `updatePaymentLink`) gönderilen sınır eskisinin yerine geçer, gönderilmezse eskisi kalır; iki değeri de boş `MaxInstallments.builder().build()` (`{"individual": null, "commercial": null}`) sınırı kaldırır. Yanıtta `getMaxInstallments()` (`getIndividual()`, `getCommercial()`) döner, sınır yoksa `null`'dır.

Her `createOrder` çağrısı yeni bir sipariş ve yeni bir token açar; aynı referansla tekrar çağırsanız da önceki sipariş değişmez ve istek reddedilmez. Bankada vazgeçen müşteriyi tekrar ödemeye yollamak için yeni sipariş açabilirsiniz. Açık bir siparişi değiştirmek için `updateOrder(token)` kullanın; bunun için her yanıttaki token'ı saklayın.

Ödeme tamamlanınca müşteri, 3D'dekiyle aynı biçimde `successUrl` adresinize döner: aynı üç alan gelir, sonucu yine `retrievePayments()` ile sorarsınız. Müşteri ödeme sayfasında karttan kaynaklı bir hata alırsa size dönmez, sayfada kalıp başka kartla dener.

`response.Order` siparişi bütünüyle taşır: `getToken()`, `getReference()`, `getDescription()`, `getPaymentProviderToken()`, `getStatus()` (`OrderStatus.OPEN` / `PAID`), `requiresShipping()`, `locksCustomer()`, `emailsCustomer()`, `getMaxInstallments()` (taksit sınırı, yoksa `null`), `getItems()`, `getShippingMethod()` (müşterinin seçtiği, seçene kadar `null`), `getSubtotal()`, `getShippingAmount()`, `getTaxAmount()`, `getAmount()`, `getCurrency()`, `isTest()`, `getCreatedAt()`, `getCheckoutUrl()` (ödenebilir değilse `null`), ödeyen işlem `getTransaction()` (açıkken `null`), kupon `getDiscount()` ve müşteri `getCustomer()` (`getReference()` — referanssız açılan siparişte `null` —, `getBillingAddress()`, `getShippingAddress()`). Müşteri `OrderDetails` üzerinde de (`created.getCustomer()`) aynen durur; listelerde siparişin kendisindedir.

Kupon API'den gönderilmez; ödeyen kodu ödeme sayfasında girer. Kupon girildiyse `getDiscount()` kodu (`getCode()`) ve kalemlerden düşülen tutarı (`getAmount()`, siparişin para biriminde) verir, girilmediyse `null` döner. Siparişin `getSubtotal()`, `getTaxAmount()` ve `getAmount()` değerleri indirim düşülmüş hâlidir; kupon gönderim ücretinden düşülmez.

Sorgu ve değişiklik:

```java
import com.odemehub.request.RetrieveOrders;
import com.odemehub.request.UpdateOrder;

var order = client.retrieveOrders(RetrieveOrders.byToken(token)).getOrders().get(0);
var sameOrders = client.retrieveOrders(RetrieveOrders.byReference("SIPARIS-10233")).getOrders();
var lastWeek = client.retrieveOrders(RetrieveOrders.latest()).getOrders();

if (order.isPaid()) {
    order.getTransaction().getToken();   // iade / iptal / retrievePayments için
}

// Yalnızca gönderdiğiniz alanlar yazılır; kalem gönderirseniz eski kalemlerin hepsinin yerine geçer.
client.updateOrder(UpdateOrder.builder(token)
    .items(items)
    .description("Hediye paketli")
    .clear("cancel_url")           // bir alanı boşaltmak için adını verin
    .build());
```

Gönderdiğiniz müşteri alanları siparişteki müşterinin üzerine yazılır; yeni bir referans eskisinin yerine geçer. Ödenmiş ya da ödemesi sürmekte olan sipariş değiştirilemez; istek `token` alanında reddedilir.

Müşteri ödedikten sonra sekmeyi kapatırsa tarayıcı `successUrl` adresinize hiç dönmez; panelde `order.paid` webhook'u tanımlayın (bkz. [Webhook](#webhook)). Siparişin bütün denemelerini (reddedilenler dahil) görmek için `retrievePayments(RetrievePayments.byReference(...))` listesinde `getOrderToken()` değerine bakın.

## Ödeme linki

Ödeme linki, adresi bilen herkesin tekrar tekrar ödeyebildiği bir sayfadır; kapatılana ya da son günü geçene kadar ödeme alır. Müşteri istemez; ödeyen kişi kendini sayfada tanıtır.

```java
import com.odemehub.enums.Currency;
import com.odemehub.request.CreatePaymentLink;

var link = client.createPaymentLink(CreatePaymentLink.builder()
    .items(items)
    .currency(Currency.TRY)
    .reference("LINK-77")             // isteğe bağlı, en az bir rakam; verilmezse geçit verir
    .description("Atölye kaydı")
    .expiresAt("2026-12-31")          // son gün, çalışma alanınızın saat diliminde; verilmezse süresiz
    .emailsCustomer(true)             // ödeme geçince ödeyene, sayfada verdiği adrese e-posta gider; verilmezse gitmez
    .build()).getPaymentLink();

link.getToken();         // linki sonra sorgulamak ve değiştirmek için saklayın
link.getCheckoutUrl();   // müşteriyle paylaşacağınız adres
```

Her `createPaymentLink` çağrısı yeni bir link ve yeni bir token açar; aynı referansla tekrar çağırsanız da önceki link değişmez. Var olan linki `updatePaymentLink(token)` ile değiştirin.

**Tutar tipi** (`amountType`, `AmountType`) ödeyenin ne ödeyeceğini belirler:

| Değer | Ödeyen ne öder |
| --- | --- |
| `FIXED` (varsayılan) | Sizin yazdığınız kalemleri. `items` yalnız bu tipte zorunludur. |
| `CUSTOM` | Kendi yazdığı tutarı. |
| `PREDEFINED` | `predefinedAmounts` listesinden seçtiği tutarı (en çok 10). |
| `PREDEFINED_AND_CUSTOM` | Listeden seçtiği ya da kendi yazdığı tutarı. |

Tutarı ödeyenin seçtiği linklerde kalem gönderilmez (gönderilirse yok sayılır); ödeme `itemName` adlı tek kalem olarak alınır ve zorunludur. `taxRate` bu kalemin vergi oranıdır; `taxMode` oranın ödenen tutarın içinde mi (`TaxMode.INCLUSIVE`, varsayılan: 100 ödenir, %20'de 83,33 + 16,67 vergi) üstüne mi (`TaxMode.EXCLUSIVE`: 100 yazılır, 120 çekilir) olduğunu söyler.

**Para birimi tipi** (`currencyType`, `CurrencyType`): `FIXED` (varsayılan) link `currency` ile ödenir; `SELECTABLE` linkte ödeyen `currency` ve `currencies` listesindekiler arasından seçer, `currencies` bu tipte zorunludur.

```java
import com.odemehub.enums.AmountType;
import com.odemehub.enums.CurrencyType;
import com.odemehub.enums.TaxMode;

var consulting = client.createPaymentLink(CreatePaymentLink.builder()
    .amountType(AmountType.PREDEFINED_AND_CUSTOM)
    .itemName("Danışmanlık")                             // tutarı ödeyen seçtiğinde zorunlu
    .predefinedAmounts(List.of("1000.00", "2500.00", "5000.00"))
    .taxRate("20")
    .taxMode(TaxMode.EXCLUSIVE)                          // 1000 seçilirse 1200 çekilir
    .currency(Currency.TRY)                              // sayfa bununla açılır
    .currencyType(CurrencyType.SELECTABLE)
    .currencies(List.of(Currency.USD, Currency.EUR))     // ödeyenin seçebileceği diğer para birimleri
    .build()).getPaymentLink();

consulting.getAmount();       // null: tutarı ödeyen seçer
consulting.getCurrencies();   // [TRY, USD, EUR]
```

`response.PaymentLink`: `getToken()`, `getReference()`, `getDescription()`, `getPaymentProviderToken()`, `getAmountType()`, `getItemName()`, `getPredefinedAmounts()`, `getTaxRate()`, `getTaxMode()`, `getItems()`, `getSubtotal()`, `getTaxAmount()`, `getAmount()`, `getCurrency()`, `getCurrencyType()`, `getCurrencies()`, `emailsCustomer()`, `getMaxInstallments()` (taksit sınırı, yoksa `null`; bkz. [Sipariş](#sipariş-ödeme-sayfası)), `isActive()` (açık ve son günü geçmemiş), `isTest()`, `getExpiresAt()` (son an, ISO 8601 UTC), `getCheckoutUrl()` (ödenemiyorsa `null`), `getCreatedAt()`; sorgu yanıtında ayrıca `getTransactions()` (son 50 deneme), `getTransactionsCount()` ve `successful()`. Tutarı ödeyenin seçtiği linkte `getSubtotal()`, `getTaxAmount()` ve `getAmount()` `null` döner, `getItems()` boştur; `getItemName()` ve `getPredefinedAmounts()` kullanılmayan tipte `null`'dır. `getCurrencies()` `SELECTABLE` linkte `currency` dahil listedir, `FIXED` linkte `null`'dır.

```java
import com.odemehub.request.RetrievePaymentLinks;
import com.odemehub.request.UpdatePaymentLink;

var details = client.retrievePaymentLinks(RetrievePaymentLinks.byToken(token)).getPaymentLinks().get(0);
details.isActive();
details.getTransactionsCount();   // linkteki toplam deneme sayısı
details.getTransactions();        // son 50 deneme, yeniden eskiye
details.successful();             // bunlardan geçenler

client.updatePaymentLink(UpdatePaymentLink.builder(token).isActive(false).build());   // kapat
client.updatePaymentLink(UpdatePaymentLink.builder(token).expiresAt("2027-01-31").build());   // süresi geçmiş linki yeni tarihle aç
client.updatePaymentLink(UpdatePaymentLink.builder(token)
    .amountType(AmountType.CUSTOM)
    .itemName("Serbest ödeme")
    .clear("predefined_amounts", "tax_rate")   // bir alanı boşaltmak için adını verin
    .build());
```

Yalnızca gönderdiğiniz alanlar yazılır; kalem gönderirseniz eski kalemlerin hepsinin yerine geçer. Değiştirilecek hiçbir alan vermeden (yalnız token'la) çağrılırsa geçit `ValidationException` (422) döner. `clear(...)` ile `expires_at`, `description`, `payment_provider_token`, `item_name`, `predefined_amounts`, `tax_rate` ve `currencies` boşaltılabilir. Değişiklikten sonra `FIXED` olan linkin kalemi yoksa (ödeyenin seçtiği tutardan `FIXED`'e dönerken kalem göndermediyseniz) istek `payment_link.items` alanında reddedilir. Süresi geçmiş link yeni bir `expiresAt` verilince (ya da `expires_at` boşaltılınca) yeniden ödeme alır. Ödemesi sürmekte olan link de değiştirilebilir; sonraki ödemeler yeni hâliyle alınır.

Panelde açılan linkler de aynı uçlarla, token'ı ya da referansıyla bulunur. Linkle ödeyen kişi müşteri listenize yazılmaz ve kartı saklanmaz. Linkin 50'den eski denemeleri `retrievePayments()` ile tarih aralığıyla okunur.

### Link ödemeleri

Linkte her ödeyen için bir **link ödemesi** açılır: ne ödendiği, hangi linkte, kimin ödediği ve ödemeyi geçiren işlem. Link ödemesini ödeyen açar, siz yalnızca sorgularsınız. Referansı geçidin verdiği `LINKPAY1`, `LINKPAY2`… numarasıdır; linkin kendi referansı ödemelerini getirmez.

```java
import com.odemehub.request.RetrieveLinkPayments;

var linkPayments = client.retrieveLinkPayments(RetrieveLinkPayments.latest());   // ya da byToken, byReference("LINKPAY1"), between(...)

for (var linkPayment : linkPayments.paid()) {
    linkPayment.getPaymentLinkToken();               // hangi linkte
    linkPayment.getAmount();                         // ödenen tutar, kupon düşülmüş
    linkPayment.getCurrency();
    linkPayment.getCustomer().getBillingAddress();   // ödeyenin fatura bilgisi; getReference() her zaman null
    linkPayment.getTransaction().getToken();         // iade / iptal / retrievePayments için
}
```

`response.LinkPayment`: `getToken()`, `getReference()`, `getPaymentLinkToken()`, `getPaymentLinkReference()`, `getPaymentProviderToken()`, `getStatus()` (`LinkPaymentStatus.OPEN` / `PAID`; `isPaid()` kısayolu), `getItems()` (ödendiği andaki kalemler), `getSubtotal()`, `getTaxAmount()`, `getAmount()`, `getDiscount()`, `getCurrency()`, `getCustomer()` (`getBillingAddress()`; ödeyen bilgi vermeden `null`), `isTest()`, `getCreatedAt()` ve ödeyen işlem `getTransaction()` (açıkken `null`). Ödeyen ödeme sayfasında kupon girdiyse tutarlar indirim düşülmüş hâlidir.

## Abonelikler

Müşteriden dönem dönem tahsilat yapmak için abonelik açarsınız. İlk ödeme geçidin kendi sayfasında yapılır ve kart müşteriye saklanıp varsayılan kartı olur; sonraki yenilemeler müşterinin varsayılan kartından (son ödeme yaptığı kart) çekilir. Abonelik, siparişle aynı alanları (kalemler, gönderim, müşteri, adresler) ve ek olarak dönemi alır.

```java
import com.odemehub.enums.Period;
import com.odemehub.request.CreateSubscription;

var subscription = client.createSubscription(CreateSubscription.builder()
    .reference("UYELIK-4471")
    .period(Period.MONTHLY)             // DAILY | WEEKLY | MONTHLY | ANNUALLY
    .renewalLimit(12)                   // isteğe bağlı; verilmezse iptal edilene kadar sürer
    .items(List.of(Item.builder().name("Premium üyelik").unitAmount("149.90").quantity(1).taxRate("20").build()))
    .successUrl("https://magazam.com/tesekkurler")
    .customer(Customer.builder().reference("musteri-88").build())   // referans zorunlu
    .emailsCustomer(true)               // her durum değişiminde fatura adresindeki e-postaya bilgilendirme gider
    .build()).getSubscription();

subscription.getToken(); // aboneliği sonra sorgulamak ve değiştirmek için saklayın

return "redirect:" + subscription.getCheckoutUrl();
```

Siparişte olduğu gibi her `createSubscription` çağrısı yeni bir abonelik ve yeni bir token açar; aynı referansla tekrar çağırmak önceki aboneliği değiştirmez.

Aboneliğin açılabilmesi için ödeme hesabının kart saklayabiliyor ve 3D ödeme alabiliyor olması, **Kayıtlı Kartlar** modülünün de açık olması gerekir; aksi halde istek `subscription.payment_provider_token` alanında reddedilir.

Dönem bitince yeni dönem müşterinin varsayılan kartından çekilir. Banka kabul etmezse çekim beş kez denenir; bu sırada abonelik `active` kalır. Son deneme de olmazsa abonelik `past_due` olur ve panelde tanımlı webhook adresinize `subscription.past_due` gider; o dönemin ödenebileceği adres `getCheckoutUrl()`'dedir, müşterinize siz iletirsiniz. Müşteri ödediği anda abonelik kaldığı yerden devam eder.

```java
import com.odemehub.request.RetrieveSubscriptions;

var subscription = client.retrieveSubscriptions(RetrieveSubscriptions.byToken(token)).getSubscriptions().get(0);

subscription.getStatus();                 // SubscriptionStatus: PENDING | ACTIVE | PAST_DUE | CANCELLED | COMPLETED
subscription.getRenewalsPaid();           // ödenen yenileme sayısı
subscription.getRenewal().getAmount();    // içinde bulunulan dönemin tutarı
subscription.getRenewal().getEndsAt();    // dönemin bittiği an
subscription.getNextPaymentAt();          // sonraki tahsilat
subscription.getCheckoutUrl();            // ödenmemiş dönem varsa müşteriye verilecek adres
subscription.getCustomer().getReference();
```

`RetrieveSubscriptions.byReference(...)`, `between(...)` ve `latest()` siparişteki gibi çalışır.

`locksCustomer(true)` siparişteki gibi çalışır; yanıt da siparişteki gibi `requiresShipping()`, `locksCustomer()` ve `emailsCustomer()` taşır. Taksit sınırı (`maxInstallments`, yanıtta `getMaxInstallments()`) da siparişteki gibidir. `emailsCustomer(true)` açıkken dönem ödemesi alınamazsa ödeme sayfasının bağlantısı doğrudan müşteriye gider, size ayrıca e-posta gelmez.

Ödeyen ilk ödemede kupon girdiyse `getDiscount()` o kuponu (`getCode()`, `getAmount()`) verir, girmediyse `null` döner. Kupon yalnız ilk ödemeye uygulanır: aboneliğin kendi `getSubtotal()`, `getTaxAmount()` ve `getAmount()` değerleri indirimsizdir, ilk ödemede çekilen tutar ilk dönemin `getRenewal().getAmount()` değerindedir.

Değiştirmek ve iptal etmek için `updateSubscription()` kullanılır. İlk ödemeden önce her alan değişebilir; ilk ödemeden sonra yalnızca iptal, ödeme sayısı, dönem ve aynı kalemlerin birim fiyatı değişebilir; müşteri dahil başka bir alan gönderirseniz `ValidationException`. Gönderdiğiniz kalemler henüz ödenmemiş bütün yenilemelerin fiyatını değiştirir.

```java
import com.odemehub.enums.SubscriptionStatus;
import com.odemehub.request.UpdateSubscription;

// Kalemleri değiştir
client.updateSubscription(UpdateSubscription.builder(token).items(newItems).build());

// İptal: ödenmiş günler yanmaz, iade yapılmaz
var abandoned = client.updateSubscription(UpdateSubscription.builder(token).status(SubscriptionStatus.CANCELLED).build()).getSubscription();
cancelled.getCancelledAt();
```

İptal edilen abonelikte müşteri ödediği dönemin sonuna kadar hizmeti almaya devam eder ve bir daha tahsilat yapılmaz.

## Webhook

Sipariş ödendiğinde, link ödemesi alındığında, abonelik durum değiştirdiğinde, API ödemesi bittiğinde, bir ödeme iade ya da iptal edildiğinde, POS satışı sonuçlandığında ve banka hesabına para girdiğinde ya da hesaptan çıktığında geçidin **kendi sunucusu** imzalı bir JSON POST gönderir. Müşteri sekmeyi kapatıp `callbackUrl` / `successUrl` adresinize hiç dönmese de bu bildirim gelir. Adresler kodda verilmez; panelde **Ödeme Ayarları → Webhook** sayfasında tanımlanır. Bir adres birden çok olayı dinleyebilir; **Tüm olaylar** seçilirse her olay o adrese gelir. Aynı olay birden çok adreste seçilirse bildirim her adrese ayrı gider.

| Kaynak | Olaylar |
| --- | --- |
| Sipariş | `order.paid`, `order.payment_refunded`, `order.payment_cancelled` |
| Ödeme linki | `payment_link.paid`, `payment_link.payment_refunded`, `payment_link.payment_cancelled` |
| Abonelik | `subscription.active`, `subscription.past_due`, `subscription.cancelled`, `subscription.ended`, `subscription.completed`, `subscription.payment_refunded`, `subscription.payment_cancelled` |
| API ödemesi | `transaction.successful`, `transaction.failed`, `transaction.expired`, `transaction.payment_refunded`, `transaction.payment_cancelled` |
| POS satışı | `pos_sale.completed`, `pos_sale.failed`, `pos_sale.abandoned` |
| Banka hareketi | `bank_transaction.received` (gelen para), `bank_transaction.sent` (giden para) |

Sipariş, link ya da abonelikte alınan ödeme için `transaction.*` gelmez; o kaynağın kendi olayı gelir.

`bank_transaction.*` olayları **Banka Hareketleri** modülünü ister. Geçit hareketi bankadan okuduğunda gelir; her hesap saatte bir okunur. Hesap eklenirken okunan son 7 günün hareketleri için gelmez. Gövde yalnızca hareketin token'ını (`getBankTransactionToken()`) taşır; tutarı ve karşı tarafı `retrieveBankTransactions` verir.

**Webhook nihai sonuç değildir.** Gövde yalnızca kaynağın token'ını (link olaylarında yanında link ödemesinin, para hareketi varsa ödemenin token'ını) taşır; tutar, durum ya da `discount` taşımaz. Kararı, token ile geçide sorduğunuz yanıta göre verin ve yanıtı kendi kaydınızla (referans, tutar, durum) karşılaştırın. Gövdeyi **ham** (`byte[]`) okuyun; bir nesneye çevirip yeniden yazarsanız imza tutmaz.

```java
import com.odemehub.exception.SignatureException;
import com.odemehub.request.RetrieveBankTransactions;
import com.odemehub.request.RetrieveLinkPayments;
import com.odemehub.request.RetrieveOrders;
import com.odemehub.request.RetrievePOSSales;
import com.odemehub.request.RetrievePayments;
import com.odemehub.request.RetrieveSubscriptions;

@PostMapping("/odemehub/webhook")
public ResponseEntity<Void> webhook(
    HttpServletRequest request,
    @RequestBody byte[] payload,
    @RequestHeader(value = "X-Timestamp", required = false) String timestamp,
    @RequestHeader(value = "X-Signature", required = false) String signature
) {
    com.odemehub.response.Webhook webhook;

    try {
        webhook = client.webhook(request.getMethod(), request.getRequestURI(), payload, timestamp, signature);
    } catch (SignatureException exception) {
        return ResponseEntity.status(401).build();
    }

    webhook.getId();      // aynı bildirim tekrar gelebilir; bununla ayıklayın
    webhook.getEvent();   // "order.paid", "subscription.active" ...

    if (webhook.getOrderToken() != null) {
        var order = client.retrieveOrders(RetrieveOrders.byToken(webhook.getOrderToken())).getOrders().get(0);
        order.getStatus();                               // OrderStatus.PAID
        order.getTransaction().getPaymentStatus();       // PaymentStatus.REFUNDED ...
    } else if (webhook.getLinkPaymentToken() != null) {   // payment_link.*
        var linkPayment = client.retrieveLinkPayments(RetrieveLinkPayments.byToken(webhook.getLinkPaymentToken())).getLinkPayments().get(0);
        linkPayment.getPaymentLinkToken();               // webhook.getPaymentLinkToken() ile aynı
        linkPayment.getTransaction().getPaymentStatus(); // PaymentStatus.PAID, REFUNDED ...
    } else if (webhook.getSubscriptionToken() != null) {
        var subscription = client.retrieveSubscriptions(RetrieveSubscriptions.byToken(webhook.getSubscriptionToken())).getSubscriptions().get(0);
    } else if (webhook.getTransactionToken() != null) {   // transaction.*
        var transaction = client.retrievePayments(RetrievePayments.byToken(webhook.getTransactionToken())).getPayments().get(0);
    } else if (webhook.getPosSaleToken() != null) {      // pos_sale.*
        var posSale = client.retrievePOSSales(RetrievePOSSales.byToken(webhook.getPosSaleToken())).getPosSales().get(0);
        posSale.getStatus();                             // POSSaleStatus.COMPLETED, FAILED, ABANDONED
    } else if (webhook.getBankTransactionToken() != null) {   // bank_transaction.*
        var movement = client.retrieveBankTransactions(RetrieveBankTransactions.byToken(webhook.getBankTransactionToken())).getBankTransactions().get(0);
        movement.getAmount();                            // "22164.96" giren, "-40.00" çıkan
    }

    return ResponseEntity.noContent().build();
}
```

Link olaylarında `getPaymentLinkToken()` ile birlikte `getLinkPaymentToken()` da gelir. Abonelik ve link ödemelerinin iade/iptal olaylarında `getTransactionToken()` da gelir; `retrievePayments()` yanıtındaki `getOrderToken()` / `getPaymentLinkToken()` / `getLinkPaymentToken()` / `getSubscriptionToken()` ödemenin gerçekten o kaynağa ait olduğunu gösterir. Yalnızca doğrulamak için `client.verifyWebhook(...)` `boolean` döner.

İlk gönderim olaydan 30 saniye sonra yapılır. 2xx dışında bir yanıt (ya da yanıtsızlık) başarısız sayılır; geçit 60 sn, 5 dk, 15 dk ve 30 dk arayla toplam 5 kez dener ve yönlendirmeleri izlemez. Adres panelden kapatılır ya da silinirse otomatik gönderimler durur. Ulaşmayan bildirimler panelde ilgili kaydın sayfasında HTTP kodu ve yanıtıyla listelenir; denemeleri biten bildirim oradan elle yeniden gönderilebilir. Elle gönderim beklemeden, aynı `id` ve gövdeyle, bildirim kaydındaki adrese gider.

## Ödeme hangi hesaptan geçer

`paymentProviderToken` verirseniz ödeme o hesaptan geçer; sipariş, ödeme linki ve abonelik açarken de aynı alan vardır ve müşteri ödeme sayfasında o hesaptan öder. Vermezseniz hesabı çalışma alanınız seçer: panelde **Ödeme Ayarları → Gate (Yönlendirme)** altındaki kurallar sırayla denenir ve ödemenin karşıladığı ilk kural hesabı belirler. Kurallar kartın bankasına, şemasına, programına, tipine, ticari kart olup olmadığına, tutara ve para birimine bakabilir. Hiçbir kural tutmazsa ödeme varsayılan hesaptan geçer.

- Kuralın hesabı ödemeyi alamıyorsa (ödeme türünü ya da para birimini desteklemiyorsa) o kural atlanır.
- Kayıtlı kartla ödeme her zaman kartın saklandığı hesaptan geçer; bu ödemede `paymentProviderToken` gönderilmez.
- Taksitleri `retrieveBin()` ile gösteriyorsanız orada da hesap vermeyin: taksitler ödemenin gideceği hesaptan gelir ve çekilen tutar gösterdiğinizle aynı olur.

## Kur çevirisi

Panelde **Ödeme Ayarları → Kur Çevirici** altında bir kural tanımladıysanız, o para biriminde gelen ödeme karttan kuralın para biriminde çekilir. Örneğin 100 USD istersiniz, karttan 4.985,56 TRY çekilir. Kur, TCMB'nin güncel döviz satış kuru ve üzerine eklediğiniz marjdır ya da sizin girdiğiniz sabit kurdur.

İsteğinizde hiçbir şey değişmez: tutarı ve para birimini her zamanki gibi gönderirsiniz. Yanıttaki `getConversion()` karttan ne çekildiğini söyler:

```java
var payment = client.regularPayment(RegularPayment.builder()
    .amount("100.00")
    .currency(Currency.USD)
    // ...
    .build());

if (payment.getConversion() != null) {
    payment.getConversion().getAmount();   // 4985.56
    payment.getConversion().getCurrency(); // Currency.TRY
    payment.getConversion().getRate();     // 49.855560
}
```

- Çevrilmeyen ödemede `getConversion()` `null` döner. `retrievePayments()` aynı bilgiyi yeniden verir.
- İade tutarını çekilen para biriminde gönderin (yukarıdaki örnekte TRY).
- Güncel kur alınamıyorsa ödeme alınmaz; `422` ile `transaction.currency` alanında hata döner. Birkaç dakika sonra tekrar deneyin.

## Kart sorgusu ve taksitler

Kart numarasının ilk hanelerinden kartın kim tarafından verildiğini, hangi programa ait olduğunu ve tutarın kaç taksite bölünebileceğini sorar. Hiçbir şey çekilmez.

```java
import com.odemehub.request.RetrieveBin;

var bin = client.retrieveBin(RetrieveBin.builder().bin("54003600").amount("450.00").build());

if (bin.getResult().isSuccessful()) {
    bin.getIssuerName();   // Garanti Bankası
    bin.getProgram();      // Bonus
    bin.getScheme();       // CardScheme.MASTERCARD
    bin.getType();         // CardType.CREDIT
    bin.isCommercial();

    for (var installment : bin.getInstallments()) {
        // 3 taksitte ayda 157.87, toplam 473.60
        System.out.println(installment.getNumber() + " x " + installment.getAmount() + " = " + installment.getTotal());
    }
}
```

Kartın tamamını göndermeyin; ilk 6-8 hane yeter ve yalnızca o kadarı kabul edilir. Sorgu başarısız dönebilir: kart tanınmıyor olabilir ya da hesabınızın sağlayıcısı taksit vermiyor olabilir. İki durumda da satışı durdurmayın, tek çekimle devam edin.

## Tutarlar ve taksit

İki tutar vardır ve karıştırılmamalıdır:

| Alan | Anlamı |
| --- | --- |
| `amount` | **Karttan çekilecek** tutar. Vade farkı varsa içindedir. |
| `baseAmount` | **Sattığınız** tutar, vade farkından önceki hâli. Gönderilmezse `amount` ile aynı kabul edilir; `amount`'tan büyük olamaz. |

Taksit 1 ile 12 arasındadır ve yalnızca Türk Lirası ödemelerde yapılır. USD, EUR ya da GBP ödemede `installmentNumber` `1` olmalıdır ve `retrieveBin()` taksit listesini boş döner; kur çevirisiyle TRY'den başka bir para birimine çekilen ödeme için de aynısı geçerlidir.

Taksitsiz satışta ikisi eşittir ve `baseAmount` göndermenize gerek yoktur. Taksitli satışta `retrieveBin` size o taksidin toplamını verir; onu `amount` olarak, sattığınız tutarı `baseAmount` olarak gönderin:

```java
var payment = client.regularPayment(RegularPayment.builder()
    .reference("SIP-10234")
    .amount("473.60")        // 3 taksitin toplamı
    .baseAmount("450.00")    // satılan tutar
    .installmentNumber(3)
    // ...
    .build());
```

Bazı sağlayıcılar vade farkını kendileri ekler; geçit bunu bilir ve gerekirse sağlayıcıya taban tutarı gönderir. Sizin tarafınızda değişen bir şey yoktur.

## Kayıtlı kartlar

Müşterinin kartını saklayıp sonraki ödemelerde numara sormadan çekim yapabilirsiniz. Kart, müşterinin sizdeki referansıyla müşteriye bağlanır; **Kayıtlı Kartlar** modülünün açık olması ve ödeme hesabının kart saklayabilmesi gerekir.

```java
import com.odemehub.request.CreateSavedCard;
import com.odemehub.request.DeleteSavedCard;
import com.odemehub.request.RetrieveSavedCards;
import com.odemehub.request.UpdateSavedCard;

// Ödeme sırasında saklamak için: karta shouldSave(true) verin, müşteriye referans verin.
// Ödeme olmadan saklamak için (müşteride referans ve fatura adresinin tamamı zorunlu; Varsayılan Ödeyen açıksa adres eksik olabilir ya da hiç verilmeyebilir);
// sağlayıcı kartı alınca müşteri gönderdiğiniz bilgilerle listenize yazılır:
var kept = client.createSavedCard(CreateSavedCard.builder().customer(customer).card(card).build());
kept.getSavedCard();   // saklanamadıysa null; nedeni getResult().getMessage()

// Müşterinin kartları: varsayılan önce, sonra eskiden yeniye
var cards = client.retrieveSavedCards(RetrieveSavedCards.byReference("musteri-88"));
String token = cards.getSavedCards().get(0).getToken();

client.updateSavedCard(new UpdateSavedCard(token));   // varsayılan yap
client.deleteSavedCard(new DeleteSavedCard(token));   // sağlayıcıdan ve geçitten sil
```

Kayıtlı kartla ödeme alırken `card` yerine kartın token'ını verin; müşterinin referansı kartın saklandığı referansla aynı olmalıdır:

```java
var payment = client.regularPayment(RegularPayment.builder()
    .reference("SIP-10235")
    .amount("120.00")
    .installmentNumber(1)
    .ip(request.getRemoteAddr())
    .customer(customer)
    .savedCardToken(token)
    .build());
```

`card` ile `savedCardToken` birlikte gönderilmez; ikisi birden ya da hiçbiri verilirse geçit isteği reddeder.

Kart saklayan bir ödemenin yanıtında `payment.getSavedCard()` dolu gelir; kartın token'ını oradan öğrenirsiniz. Kart her yerde token ile adlandırılır; yanıtlardaki `getCustomer().getReference()` kartın kimin için saklandığını söyler.

## Banka hareketleri

Banka hesaplarınızı ekleyip hesaplarınıza giren ve çıkan parayı geçitten okuyabilirsiniz. **Banka Hareketleri** modülünün açık olması gerekir; kapalıysa bütün uçlar `ForbiddenException` (403) alır. Bugün Enpara hesapları eklenebilir; hangi bankaların eklenebildiğini ve her birinin hangi kimlik bilgilerini istediğini `retrieveBanks` söyler.

```java
import com.odemehub.request.CreateBankAccount;
import com.odemehub.request.DeleteBankAccount;
import com.odemehub.request.RetrieveBankAccounts;
import com.odemehub.request.RetrieveBanks;
import com.odemehub.request.UpdateBankAccount;

for (var bank : client.retrieveBanks(new RetrieveBanks()).getBanks()) {
    bank.getId();       // "enpara": hesabı eklerken provider
    bank.getFields();   // istenen kimlik bilgileri: getKey() "client_id", getLabel() "Client ID"
}

// Geçit önce bankaya sorar; banka kimlik bilgilerini reddederse hesap eklenmez.
var added = client.createBankAccount(CreateBankAccount.builder()
    .provider("enpara")
    .name("Enpara TL")
    .iban("TR12 0011 1000 0000 0012 3456 78")   // boşluklu ya da boşluksuz
    .settings(Map.of(
        "client_id", "...",
        "client_secret", "...",
        "access_token", "...",
        "refresh_token", "..."))
    .build());

if (!added.getResult().isSuccessful()) {
    added.getResult().getMessage();   // bankanın kendi mesajı; getBankAccount() null
}

String token = added.getBankAccount().getToken();   // hareketleri bununla sorarsınız; saklayın

var accounts = client.retrieveBankAccounts(RetrieveBankAccounts.all()).getBankAccounts();   // ya da byTokens(token, ...)
accounts.get(0).getSyncedAt();    // bankadan son okunduğu an; henüz okunmadıysa null
accounts.get(0).getLastError();   // son okuma neden başarısız oldu; başarılıysa null

client.updateBankAccount(UpdateBankAccount.builder(token).name("Enpara Ana Hesap").build());
client.updateBankAccount(UpdateBankAccount.builder(token)
    .settings(Map.of("access_token", "...", "refresh_token", "..."))   // yalnız değişenler
    .build());
client.deleteBankAccount(new DeleteBankAccount(token));   // hesabın bütün hareketleriyle birlikte
```

- IBAN boşlukları silinip büyük harfe çevrildikten sonra `TR` ile başlayan 26 karakter olmalıdır; aynı IBAN çalışma alanına bir kez eklenir. Biçim, eksik kimlik bilgisi ya da tanınmayan banka `ValidationException` (422) alır.
- Bankanın kimlik bilgilerini reddetmesi istisna değildir: ödeme reddi gibi `getResult().isSuccessful()` `false` döner ve hesap eklenmez ya da değişmez.
- Kimlik bilgileri hiçbir yanıtta dönmez. Hesabın bankası ve IBAN'ı değişmez; başka IBAN başka hesaptır. `updateBankAccount` ne ad ne kimlik bilgisi verilmeden çağrılırsa `ValidationException` (422) alır.
- Güncellenen ya da silinen hesabın token'ı çalışma alanınızda yoksa `NotFoundException` (404) atılır. `retrieveBankAccounts` bulunamayan token'da boş liste döner.

Hareketler hesapların token'larıyla, bankanın hareketi işlediği güne göre sorulur:

```java
import com.odemehub.request.RetrieveBankTransactions;

var page = client.retrieveBankTransactions(RetrieveBankTransactions.builder(token)   // 1–50 hesap
    .between("2026-10-20", "2026-10-26")   // en fazla 7 gün; verilmezse son 7 gün
    .perPage(250)                          // en fazla 250; page verilip perPage verilmezse 50, ikisi de verilmezse 250
    .page(1)
    .build());

for (var movement : page.getBankTransactions()) {
    movement.getBookedAt();      // bankanın işlediği an, UTC
    movement.getAmount();        // "22164.96" giren, "-40.00" çıkan
    movement.getCurrency();      // Currency.TRY
    movement.getBalanceAfter();  // hareketten sonraki bakiye; banka vermezse null
    movement.getDescription();
    movement.getCounterpartyIban();
}

page.getPagination().hasMorePages();   // sonraki sayfa için page(2)

client.retrieveBankTransactions(RetrieveBankTransactions.byToken(movementToken));   // tek hareket
```

Hareketler bankadan değil geçidin sakladığı kayıtlardan okunur. Geçit her hesabı saatte bir bankadan çeker, bu yüzden en yeni hareketler bir saate kadar geride olabilir; hesap eklenince son 7 günün hareketleri çekilir. Tarihler çalışma alanınızın saat diliminde, iki uç dahildir. Birden çok hesap verilirse hareketler bankanın tarihine göre iç içe, eskiden yeniye sıralanır. Yeni hareketi `bank_transaction.received` ve `bank_transaction.sent` [webhook'ları](#webhook) haber verir; bildirimdeki token `RetrieveBankTransactions.byToken(...)` ile sorulur (hesap ve gün verilmez).

## POS satışları

Satışı çalışma alanınızın POS cihazına gönderip ödemesini orada aldırır, mali fişini cihaza kestirirsiniz. **Fiziksel POS** modülünün açık olması gerekir; kapalıysa bütün uçlar `ForbiddenException` (403) alır. POS cihazları yalnız panelden (**POS Cihazları**) eklenir; API'de cihaz ucu yoktur. Cihazın token'ı paneldedir; `posDeviceToken` verilmezse satış varsayılan cihaza gider.

```java
import com.odemehub.enums.POSPaymentType;
import com.odemehub.request.CreatePOSSale;
import com.odemehub.request.POSSaleItem;
import com.odemehub.request.POSSalePayment;

var sent = client.createPOSSale(CreatePOSSale.builder()
    .reference("SAT-1001")                 // en fazla 64; harf, rakam, . _ -
    .posDeviceToken("...")                 // isteğe bağlı; verilmezse varsayılan cihaz
    .paymentType(POSPaymentType.CARD)      // CASH, CARD ya da SPLIT
    .items(
        POSSaleItem.builder()
            .name("Çay")                   // fişe ilk 40 karakteri basılır
            .quantity(2)
            .unitAmount("50.00")           // KDV dahil birim fiyat
            .taxRate(20)                   // 0, 1, 10 ya da 20
            .discountAmount("10.00")       // isteğe bağlı satır indirimi
            .build())
    .build());

var posSale = sent.getPosSale();
posSale.getToken();    // satışı bununla sorar ya da satıştan vazgeçersiniz; saklayın
posSale.getStatus();   // genelde POSSaleStatus.PENDING
posSale.getAmount();   // "90.00": kalemlerin toplamı, indirimler düşülmüş

// Parçalı ödeme: en fazla 1 nakit, 1–5 kart; 2–6 parçanın toplamı satış tutarına eşit olmalı
client.createPOSSale(CreatePOSSale.builder()
    .reference("SAT-1002")
    .paymentType(POSPaymentType.SPLIT)
    .payments(
        new POSSalePayment(POSPaymentType.CASH, "250.00"),
        new POSSalePayment(POSPaymentType.CARD, "750.00"))
    .items(POSSaleItem.builder().name("Ceket").quantity(1).unitAmount("1000.00").taxRate(20).build())
    .build());
```

Tutar gönderilmez; satış kalemlerin toplamıdır (adet × birim fiyat − indirim). Para birimi yalnız `TRY`'dir. Yanıt hemen döner, satış kuyruktadır; cihaz kart için bir dakikaya kadar bekler. Sonucu `retrievePOSSales` ya da `pos_sale.*` webhook'u söyler.

| Durum | Anlamı |
| --- | --- |
| `PENDING` | Kuyrukta, cihaz henüz almadı |
| `PROCESSING` | Cihazda, kart ya da fiş bekleniyor |
| `PRINTED` | Fiş basıldı, Shopify siparişi henüz ödendi işaretlenmedi (yalnız Shopify POS) |
| `COMPLETED` | Ödendi, fiş basıldı |
| `UNPRINTED` | Para alındı, fiş basılamadı; fişi bastırmak için aynı referansı tekrar gönderin |
| `FAILED` | Para alınmadı ya da satış yarıda kaldı; tekrar gönderin ya da vazgeçin |
| `ABANDONED` | Satıştan vazgeçildi |
| `REFUNDED` | Tamamlandı, sonra iade edildi |

Aynı referans iki kez çekilmez (zaman aşımı, yeniden deneme):

- Satış sürüyorsa ya da tamamlandıysa aynı satış olduğu gibi döner.
- Cihazda yarıda kaldıysa (kâğıt bitti, parçalı satışın sıradaki kartı, fiş basılmadı) aynı cihazda kaldığı yerden sürer; gövde öncekiyle aynı olmalıdır, değilse `ValidationException` (422).
- Geride hiçbir şey bırakmadan başarısız olduysa ya da satıştan vazgeçildiyse yeni gövde ve cihazla aynı kayıt üzerinde baştan başlar.
- Cihazda yarım bir belge bıraktıysa `ValidationException` (422) alır; önce `abandonPOSSale` çağırın.

Çalışma alanında cihaz yoksa, cihaz başka bir satışı bekliyorsa (`pos_sale.pos_device_token` alanında) ya da parçaların toplamı tutmuyorsa da `ValidationException` (422) alırsınız.

```java
import com.odemehub.request.AbandonPOSSale;
import com.odemehub.request.RetrievePOSSales;

var page = client.retrievePOSSales(RetrievePOSSales.byReference("SAT-1001"));   // ya da byToken, between, latest
page.getPosSales().get(0).getReceiptNo();   // fiş numarası; basılmadıysa null
page.getPosSales().get(0).getScheme();      // ödenen kartın şeması; son dört hanesi getLastFourDigit()
page.getPosSales().get(0).getErrorCode();   // "ERR_NO_PAPER"; hata yoksa null

var abandoned = client.abandonPOSSale(new AbandonPOSSale(token));
if (!abandoned.getResult().isSuccessful()) {
    abandoned.getResult().getMessage();   // cihaz adımı reddetti; satış değişmedi
}
abandoned.getPosSale().getStatus();       // parçalı satışta FAILED kaldıkça tekrar çağırın; bitince ABANDONED
```

- `abandonPOSSale` yalnız API ile gönderilmiş ve `FAILED` durumundaki satıştan vazgeçer; diğerleri `ValidationException` (422) alır. Shopify POS satışlarından Shopify POS'ta vazgeçilir. Çalışma alanınızda olmayan token `NotFoundException` (404) alır.
- Cihazın adımı reddetmesi istisna değildir: `getResult().isSuccessful()` `false` döner, `getResult().getMessage()` nedenini söyler.
- `retrievePOSSales` diğer sorgular gibidir ve sayfalıdır; Shopify POS satışlarını da listeler. Onlarda `getReference()` `null`, `getShopifyOrder()` doludur (`getId()`, `getName()` "#1001").
- Webhook olayları `pos_sale.completed`, `pos_sale.failed` ve `pos_sale.abandoned`'dır; API ve Shopify POS satışları için gelir, diğer durumlar bildirim göndermez. Tekrar denenip yine başarısız olan satış için `pos_sale.failed` yeniden gelir. Gövde yalnız `getPosSaleToken()` taşır; durumu `retrievePOSSales` ile sorun.

## İade ve iptal

```java
import com.odemehub.request.CancelPayment;
import com.odemehub.request.RefundPayment;

// Gün sonu almamış ödemenin tamamını geri alır
client.cancelPayment(new CancelPayment(payment.getTransaction().getToken()));

// Tutar verilirse kısmi, verilmezse kalanın tamamı iade edilir.
// Kur çevirisiyle çekilen ödemede tutar çekilen para birimindedir.
var refund = client.refundPayment(new RefundPayment(payment.getTransaction().getToken(), "100.00"));
refund.getRefund().getType();     // RefundType.REFUND
refund.getRefund().getAmount();   // 100.00
refund.getTransaction().getPaymentStatus();   // PaymentStatus.PARTIALLY_REFUNDED
```

## İş ortakları

ödemehub'ı kendi uygulamanızın arkasında kullanan iş ortaklarına ayrı bir anahtar çifti verilir. Bu anahtarla `PartnerClient` kendi müşterileriniz için çalışma alanı açar, sorgular, modüllerini açıp kapatır ve siler. Çalışma alanının içindeki her iş (ödeme hesabı, webhook adresi, ödeme sayfası tasarımı, ödemeler) o çalışma alanının kendi anahtarlarıyla, sıradan `Client` üzerinden yapılır; açılan her çalışma alanı bu anahtarlarla birlikte döner. İş ortağı anahtarları paneldeki **Ayarlar → İş Ortaklığı** sayfasındadır. `PartnerClient` takım almaz, istekleri `/api/partner/...` altına gönderir; imza, yanıt doğrulaması ve hatalar `Client` ile aynıdır.

```java
import com.odemehub.Client;
import com.odemehub.PartnerClient;
import com.odemehub.PartnerOptions;
import com.odemehub.request.CreateLogo;
import com.odemehub.request.CreatePaymentProvider;
import com.odemehub.request.CreateTeam;
import com.odemehub.request.CreateWebhookEndpoint;
import com.odemehub.request.DeleteTeam;
import com.odemehub.request.RetrieveProviders;
import com.odemehub.request.RetrieveTeams;
import com.odemehub.request.UpdateCheckoutDesign;
import com.odemehub.request.UpdateTeamModules;

PartnerClient partner = new PartnerClient(PartnerOptions.builder()
    .baseUrl("https://sandbox.odemehub.com")
    .apiKey(System.getenv("ODEMEHUB_PARTNER_API_KEY"))
    .apiSecret(System.getenv("ODEMEHUB_PARTNER_API_SECRET"))
    .build());

var team = partner.createTeam(CreateTeam.builder()   // her alan isteğe bağlı
    .name("Ayşe Butik")
    .timezone("Europe/Istanbul")
    .modules("api", "orders", "bank_transactions")
    .build()).getTeam();
team.getSlug();        // "4829301756": Çalışma Alanı Kimliği
team.getApiKey();      // çalışma alanının kendi anahtarları; saklayın
team.getApiSecret();

Client client = partner.teamClient(team);   // aynı baseUrl, team = slug, çalışma alanının anahtarları

client.retrieveProviders(new RetrieveProviders()).getProviders();   // eklenebilen sağlayıcılar ve istedikleri ayarlar
var account = client.createPaymentProvider(CreatePaymentProvider.builder()
    .provider("iyzico")
    .name("iyzico")
    .settings(Map.of("test_api_key", "...", "test_api_secret", "..."))   // test ayarları test_ önekiyle
    .build()).getPaymentProvider();
account.getToken();   // ödemelerde paymentProviderToken

client.createWebhookEndpoint(CreateWebhookEndpoint.builder()
    .url("https://ornek.com/odemehub/webhook")
    .events("order.paid", "transaction.successful")   // ya da WebhookEvent.ORDER_PAID, ...
    .build());

String logo = client.createLogo(CreateLogo.fromBytes(Files.readAllBytes(Path.of("logo.png")))).getUrl();
client.updateCheckoutDesign(UpdateCheckoutDesign.builder()   // yalnız verilenler değişir
    .logo(logo)
    .accentColor("#1f6feb")
    .termsUrl(null)   // null kaldırır; hiç çağrılmazsa olduğu gibi kalır
    .build());

var page = partner.retrieveTeams(RetrieveTeams.all().perPage(50));   // ya da bySlugs(...); sayfalı
page.getPagination().hasMorePages();
partner.updateTeamModules(new UpdateTeamModules(team.getSlug(), "api", "orders"));   // gönderilmeyenler kapanır
partner.deleteTeam(new DeleteTeam(team.getSlug()));   // her şeyiyle, geri dönüşsüz
```

- `retrieveProviders`'dan `createLogo`'ya kadarki gateway uçları (ödeme hesapları, webhook adresleri, `updateTeam`, ödeme sayfası tasarımı ve logo) yalnız bir iş ortağının açtığı çalışma alanlarında çalışır; başka bir çalışma alanının anahtarıyla `ForbiddenException` (403) alır.
- `retrievePaymentProviders` ve `retrieveWebhookEndpoints` sayfalı değildir: `all()` hepsini, `byTokens(...)` en fazla 50 token'ı sorar. Ödeme hesabının ayarları hiçbir yanıtta dönmez.
- `updatePaymentProvider` ile `isDefault(true)` hesabı varsayılan yapar; varsayılanlık başka bir hesap varsayılan yapılınca kalkar.
- Logo base64 olarak gönderilir (JPG, PNG ya da WEBP; en fazla 2 MB ve 3000 piksel); dönen adres `updateCheckoutDesign`'da `logo` olarak verilmeden hiçbir yerde görünmez.
- İş ortağı yalnız `api`, `orders`, `subscription`, `payment_links`, `saved_cards`, `bank_transactions` ve `pos` modüllerini açıp kapatabilir; diğerleri `ValidationException` (422) alır, çalışma alanında açıksa olduğu gibi kalır. Sandbox'ta her çalışma alanı bütün modüller açık başlar ve `updateTeamModules` `ForbiddenException` (403) alır.
- Başka bir iş ortağının ya da var olmayan bir çalışma alanının numarası `NotFoundException` (404) alır.

## 1.0.11'deki değişiklikler

Kırıcı değişiklik (geçitteki adla birlikte):

- **POS satışından vazgeçme:** `cancelPOSSale` artık `abandonPOSSale`, `CancelPOSSale` artık `AbandonPOSSale`; uç `abandon-pos-sale/{token}`. Eski uç geçitten kalktığı için önceki sürümlerdeki çağrı çalışmaz. Durum `POSSaleStatus.CANCELLED` artık `POSSaleStatus.ABANDONED`, olay `pos_sale.cancelled` artık `pos_sale.abandoned` (`WebhookEvent.POS_SALE_ABANDONED`).

Eklenenler:

- **Banka hareketi webhook olayları:** `bank_transaction.received` ve `bank_transaction.sent` (`WebhookEvent.BANK_TRANSACTION_RECEIVED`, `BANK_TRANSACTION_SENT`); `Webhook` hareketin token'ını `getBankTransactionToken()` ile verir.
- **Tek hareket sorgusu:** `RetrieveBankTransactions.byToken(...)`. Token'la sorulan yanıtta `getCreatedFrom()` ve `getCreatedTo()` `null`.
- **POS satışında kart:** `POSSale` ve `POSSalePayment`'a `getScheme()` (`CardScheme`) ve `getLastFourDigit()`; cihaz bildirmezse boş.
- **`POSSaleStatus.REFUNDED` durumu:** tamamlanmış ve sonradan iade edilmiş POS satışı.

## 1.0.10'daki değişiklikler

- **Posta kodu:** `request.Address.Builder#postalCode` ve `response.Address#getPostalCode` eklendi (`postal_code`); her ülkede isteğe bağlı. Türkiye dışında (`country` `TR` değilse) `district` (eyalet / bölge) de isteğe bağlıdır, `province` şehirdir. Kırıcı değişiklik yok.

## 1.0.9'daki değişiklikler

Eklenenler:

- **Fiziksel POS satışları:** `createPOSSale`, `retrievePOSSales`, `cancelPOSSale` uçları; `CreatePOSSale`, `RetrievePOSSales`, `CancelPOSSale`, `POSSaleItem`, `POSSalePayment` istekleri; `POSSaleStatus`, `POSPaymentType` enum'ları; `POSSaleDetails`, `POSSaleList`, `POSSale`, `POSSaleItem`, `POSSalePayment`, `POSSaleDevice`, `ShopifyOrder` yanıtları. Bkz. [POS satışları](#pos-satışları).
- **POS satış webhook olayları:** `WebhookEvent.POS_SALE_COMPLETED`, `POS_SALE_FAILED`, `POS_SALE_CANCELLED` (`pos_sale.completed` / `failed` / `cancelled`); `Webhook` yanıtında `getPosSaleToken()`.

Kırıcı değişiklik yoktur; mevcut kod değişmeden çalışır.

## 1.0.8'deki değişiklikler

Eklenenler:

- **İş ortağı istemcisi:** `PartnerClient` ve `PartnerOptions` (takım yok, `/api/partner/...`); `createTeam`, `retrieveTeams`, `updateTeamModules`, `deleteTeam` uçları; `CreateTeam`, `RetrieveTeams`, `UpdateTeamModules`, `DeleteTeam` istekleri; `PartnerTeamDetails`, `PartnerTeamList`, `PartnerTeam`, `DeletedTeam` yanıtları. `teamClient(PartnerTeam)` açılan çalışma alanının `Client`'ını kurar.
- **Yalnız iş ortağı çalışma alanlarına açık uçlar:** `retrieveProviders`, `createPaymentProvider`, `retrievePaymentProviders`, `updatePaymentProvider`, `deletePaymentProvider`, `createWebhookEndpoint`, `retrieveWebhookEndpoints`, `updateWebhookEndpoint`, `deleteWebhookEndpoint`, `updateTeam`, `retrieveCheckoutDesign`, `updateCheckoutDesign`, `createLogo`; aynı adlı istekler ve `ProviderList`, `Provider`, `ProviderField`, `PaymentProviderDetails`, `PaymentProviderList`, `PaymentProvider`, `DeletedPaymentProvider`, `WebhookEndpointDetails`, `WebhookEndpointList`, `WebhookEndpoint`, `DeletedWebhookEndpoint`, `TeamDetails`, `Team`, `CheckoutDesignDetails`, `CheckoutDesign`, `LogoDetails` yanıtları. Bkz. [İş ortakları](#iş-ortakları).

Kırıcı değişiklik yoktur; mevcut kod değişmeden çalışır.

## 1.0.7'deki değişiklikler

Eklenenler:

- **Taksit sınırı:** `MaxInstallments.builder()`; sipariş, abonelik ve ödeme linki builder'larında `maxInstallments(...)`; `Order`, `Subscription` ve `PaymentLink` yanıtlarında `getMaxInstallments()` (yoksa `null`). Güncellemede `MaxInstallments.builder().build()` sınırı kaldırır.

## 1.0.6'daki değişiklikler

Eklenenler:

- **Banka hareketleri:** `retrieveBanks`, `createBankAccount`, `retrieveBankAccounts`, `updateBankAccount`, `deleteBankAccount` ve `retrieveBankTransactions` uçları; `RetrieveBanks`, `CreateBankAccount`, `RetrieveBankAccounts`, `UpdateBankAccount`, `DeleteBankAccount`, `RetrieveBankTransactions` istekleri; `BankList`, `Bank`, `BankField`, `BankAccountDetails`, `BankAccountList`, `BankAccount`, `DeletedBankAccount`, `BankTransactionList`, `BankTransaction` ve `Pagination` yanıtları. **Banka Hareketleri** modülünü ister. `retrieveBankTransactions` sayfalıdır: yanıt `getPagination()` taşır, sayfa `page(...)` ve `perPage(...)` ile seçilir. Bkz. [Banka hareketleri](#banka-hareketleri).
- **Sorgularda sayfalama:** `RetrievePayments`, `RetrieveOrders`, `RetrieveSubscriptions`, `RetrievePaymentLinks`, `RetrieveLinkPayments` ve `RetrieveSavedCards` isteklerine `page(int)` ve `perPage(int)` (sorguyu değiştirmeden yeni sorgu döner); `PaymentList`, `OrderList`, `SubscriptionList`, `PaymentLinkList`, `LinkPaymentList` ve `SavedCardList` yanıtlarına `getPagination()` (`Pagination`). Geçit artık bütün sorguları her zaman sayfalı yanıtlar ve `pagination`'ı her yanıtta döner; sayfa başına en fazla 250 kayıt, `page` verilip `perPage` verilmezse 50. Davranış değişikliği (SDK'nın değil, geçidin): sayfa istemeyen bir sorgu artık bütün kayıtları değil ilk 250 kaydı alır; daha fazlası olup olmadığını `getPagination().getTotal()` ve `hasMorePages()` söyler. SDK'da istek alanları değişmedi ve `getPagination()` savunma için `null` olabilir; kod değişmeden derlenir. `retrieveBankTransactions` de aynı kurala uyar (`perPage` en fazla 250, hiçbiri verilmezse 250). `Retrieve` artık `Retrieve<R>` biçiminde genel bir türdür. Bkz. [Sayfa sayfa sorgulamak](#sayfa-sayfa-sorgulamak).

Değişenler (yalnız açıklamalar; davranış aynı):

- **Dönüş adresleri:** `successUrl`, `cancelUrl` ve `callbackUrl` açıklamaları geçidin kuralını söyler: canlıda internetten erişilebilen `https` adresi, sandbox'ta `localhost` ve `.test` dahil her `http`/`https` adresi. `Item.image` `http` ya da `https` olabilir.
- **404:** `NotFoundException` yalnızca token'la adlanan güncelleme, silme, iade ve iptal çağrılarında atılır; sorgular bulunamayan kaydı boş liste olarak döner.
- **Belgelenen sınırlar:** bir istekte en fazla 100 kalem; `updatePaymentLink` ve `updateBankAccount` değiştirilecek bir alan olmadan (yalnız token'la) çağrılırsa geçit `ValidationException` (422) döner.
- **Teslimat adresi:** `Customer.shippingAddress` yalnızca sekiz kişi alanını alır; şirket alanları verilirse 422.
- **Link ödemesinin müşterisi:** `LinkPayment.getCustomer().getReference()` her zaman `null`; geçit link ödemesinde yalnızca fatura adresini döner.

Kırıcı değişiklik:

- `RefundStatus` kaldırıldı; geçit iade durumu döndürmediği için hiçbir yanıtta kullanılmıyordu.

## 1.0.5'teki değişiklikler

- **Varsayılan Ödeyen: fatura adresi isteğe bağlı.** `PaymentCustomer.builder().build()` `billingAddress` verilmeden de kurulur; verilmeyen adres istekte gönderilmez. `RegularPayment` ve `SecurePayment` builder'larında `customer(...)` artık zorunlu değil; verilmezse `customer` gönderilmez. Panelde Varsayılan Ödeyen açıksa geçit eksik ya da hiç gönderilmeyen fatura bilgisini varsayılan ödeyenden tamamlar; kapalıyken eksik adres eskisi gibi `ValidationException` (422) alır. `CreateSavedCard`'da `customer(...)` ve referans zorunlu kalır. Mevcut kod değişmeden çalışır.
- **403 anlatımı:** `ForbiddenException` artık iki durumu anlatır: çalışma alanının ödenmemiş bakiyesi ya da ucun modülünün kapalı olması (modülleri ödemehub açar). Plan anlatımı README'den ve açıklamalardan çıktı; abonelik ve kayıtlı kart için **Kayıtlı Kartlar** modülünün açık olması gerekir.
- Kurulum örnekleri 1.0.5'i gösterir.

## 1.0.4'teki değişiklikler

- **Sandbox'la başlayan kurulum:** README ve `Options.baseUrl` açıklaması entegrasyonu `https://sandbox.odemehub.com` üzerinde geliştirip canlıya çıkarken `baseUrl`'i `https://app.odemehub.com` yapmayı anlatır.
- **`com.odemehub.request.PaymentCustomer`:** ödemenin ve kart saklamanın müşterisi; yalnızca `reference` ve `billingAddress` (zorunlu) taşır.
- **Webhook anlatımı güncellendi:** menü **Ödeme Ayarları → Webhook**, bir adres birden çok olay (ya da **Tüm olaylar**), ilk gönderim olaydan 30 saniye sonra, kapatılan ya da silinen adrese otomatik gönderim yapılmaz, elle yeniden gönderim bildirim kaydındaki adrese gider.
- **Dokümantasyon bağlantısı:** README ve `pom.xml` `<url>` geliştirici dokümantasyonunu ([dev.odemehub.com](https://dev.odemehub.com/)) gösterir; kurulum örnekleri 1.0.4'ü gösterir.
- **Kırıcı: `RegularPayment`, `SecurePayment` ve `CreateSavedCard` builder'larında `customer(...)` artık `Customer` değil `PaymentCustomer` alır.** Geçit ödemede ve kart saklamada teslimat adresini 422 ile reddettiği için `shippingAddress` taşıyabilen `Customer` bu isteklerden çıktı. Ödeme kodunda `Customer.builder()` → `PaymentCustomer.builder()`; `billingAddress` verilmezse `build()` hata fırlatır. Sipariş ve abonelik `Customer` almaya devam eder.

## 1.0.3'teki değişiklikler

- **Müşteri kilidi ve müşteriye e-posta:** `CreateOrder`, `UpdateOrder`, `CreateSubscription` ve `UpdateSubscription` builder'larında `locksCustomer` ve `emailsCustomer`. `response.Order` ve `response.Subscription`'da `requiresShipping()`, `locksCustomer()` ve `emailsCustomer()`.
- **Kırıcı: ödeme linkinde `emailsPayer` → `emailsCustomer`.** `CreatePaymentLink` ve `UpdatePaymentLink` builder'larında ve `PaymentLink` yanıtında alanın adı değişti; geçit eski `emails_payer` adını artık kabul etmez.

## 1.0.2'deki değişiklikler

Yeni olanlar:

- **Link ödemeleri:** `retrieveLinkPayments(RetrieveLinkPayments)` ucu, `LinkPayment` / `LinkPaymentList` yanıtları ve `LinkPaymentStatus` enum'u. `PaymentTransaction`, `Transaction` ve `Webhook` link ödemesinin token'ını `getLinkPaymentToken()` ile verir.
- **Ödeme linki:** `AmountType`, `CurrencyType` ve `TaxMode` enum'ları; `CreatePaymentLink` ve `UpdatePaymentLink` builder'larında `amountType`, `itemName`, `predefinedAmounts`, `taxRate`, `taxMode`, `currencyType`, `currencies` ve `emailsPayer`; `PaymentLink` yanıtında aynı sekiz alan. `UpdatePaymentLink.clear(...)` artık `item_name`, `predefined_amounts`, `tax_rate` ve `currencies` alanlarını da boşaltır.
- **Kupon:** `Order`, `Subscription` ve `LinkPayment` üzerinde `getDiscount()` (`Discount`: `getCode()`, `getAmount()`); kupon girilmediyse `null`. Webhook gövdesinde yoktur.

Küçük kırıcı değişiklikler:

- **`create-*` artık idempotent değil:** `createOrder`, `createSubscription` ve `createPaymentLink` aynı referansla çağrılsa da her seferinde yeni kayıt ve yeni token açar; açık kayıt yeniden yazılmaz, tekrar eden referans için 422 dönmez. Referans tekil değildir; her yanıttaki token'ı saklayın ve değişiklik için `update*(token)` kullanın.
- **`CreatePaymentLink.items` isteğe bağlı:** `build()` kalemsiz linkte artık `NullPointerException` fırlatmaz; kalemler yalnız `FIXED` tipte gerekir ve eksikse geçit `ValidationException` ile reddeder.
- **Link tutarları `null` olabilir:** tutarı ödeyenin seçtiği linkte `PaymentLink.getSubtotal()`, `getTaxAmount()` ve `getAmount()` boş dizgi yerine `null` döner.
- **Link güncellemesi:** ödemesi sürmekte olan link artık değiştirilebilir.

## 1.0.1'deki kırıcı değişiklikler

1.0.1, SDK'yı geçidin bugünkü API'sine taşır ve 1.0.0 koduyla uyumlu değildir. 1.0.0'dan geçerken dikkat edilecekler:

- **Kaldırılan uçlar:** `orderPayment`, `subscriptionPayment`, `saveProduct`, `cancelSubscription`, `retrieveTransactions`, `saveCard`, `savedCards`, `defaultSavedCard`. Yerlerine: `createOrder`, `createSubscription`, kalemlerin isteğin içinde gönderilmesi (ürün kataloğu yok), `updateSubscription(...status(SubscriptionStatus.CANCELLED))`, `retrievePayments`, `createSavedCard`, `retrieveSavedCards`, `updateSavedCard`.
- **Yeni metotlar:** ödeme linki uçları, bütün güncelleme uçları ve her kaynakta tek `retrieve*` sorgusu.
- **Müşteri:** `Customer` artık `reference` + `billingAddress` + `shippingAddress` (`Address`) taşır; `channelReference`, düz adres alanları ve `TaxDetails` kalktı (şirket alanları fatura adresinde).
- **Kalemler:** `OrderItem` / `SubscriptionItem` yerine ad, fiyat, adet ve KDV oranı zorunlu tek `Item`.
- **Token parametresi:** tek kaydı adlandıran her istek parametresi `token`'dır (`new RefundPayment(token)`, `UpdateOrder.builder(token)`).
- **Yanıtlar iç içe:** ödeme bilgisi `payment.getTransaction()` altında (`getTransactionToken()`, `getChannelReference()` gibi düz kısayollar kalktı); iade `getRefund()` altında; `OrderDetails` / `SubscriptionDetails` müşteriyi hem üstte hem varlığın kendisinde taşır.
- **Enum'lar:** para birimi, dönem, durumlar, güvenlik tipi, iade tipi, kart şeması ve tipi `String` yerine `com.odemehub.enums` enum'larıdır; istekler de enum alır (`currency(Currency.TRY)`).
- **İmza:** imza artık an, metot, yol ve gövdeyi kapsar ve `X-Timestamp` başlığıyla gider (aşağıda).
- **Hatalar:** güncellenen, silinen, iade ya da iptal edilen kaydın token'ı bulunamazsa `NotFoundException` (404) atılır; eskiden bu durum 422 dönüyordu. Sorgular bulunamayan kayıtta boş liste döner. Yeni istisnalar: `ForbiddenException` (403), `NotFoundException` (404), `RateLimitException` (429).
- **İstemci tarafı denetim yok:** kart ile kayıtlı kartın birlikte verilmesi artık `build()`'de değil, geçitte reddedilir.
- **Webhook:** `orderWebhook()`, `subscriptionWebhook()`, `transactionWebhook()` yerine tek `webhook(method, path, body, timestamp, signature)` (ve `verifyWebhook()`); imza istek ve yanıtlarla aynı şemadadır. Gövde yalnızca token taşır (`getOrderToken()`, `getPaymentLinkToken()`, `getSubscriptionToken()`, `getTransactionToken()`); durum `retrieve*()` ile sorulur. Adresler panelde tanımlandığı için `SecurePayment`, `CreateOrder`, `UpdateOrder`, `CreateSubscription`, `UpdateSubscription` builder'larında `webhookUrl(...)` yok. `Signature`'ın yalnız gövdeyi imzalayan `sign(body)` / `verify(body, signature)` metotları kalktı.
- **Kanal kalktı.** `Options.builder().channelToken(...)`, isteklerdeki `channelToken(...)` ve `ChannelMessage` yoktur. Referans alanları `channelReference` yerine `reference` adını taşır (ödeme, sipariş, abonelik, link, kalem); yanıtlarda `getChannelToken()` yoktur, `getChannelReference()` yerine `getReference()`. Geri dönüşte tarayıcı `channel_reference` değil `reference` POST eder.
- **Sorgular tek uçta.** Her kaynakta tek sorgu metodu vardır: `retrievePayments`, `retrieveOrders`, `retrieveSubscriptions`, `retrievePaymentLinks`, `retrieveSavedCards`. İstek `byToken`, `byReference`, `between` ya da `latest` ile kurulur; yanıt her zaman listedir, bulunamayan kayıt `NotFoundException` değil boş listedir. GET isteği kalmadı.
- **Gönderim:** sipariş ve abonelik `requiresShipping` ile ödeme sayfasında gönderim adresi ister; gönderim yöntemleri panelde tanımlanır, istekte gönderilmez. Yanıtta yalnızca ödeyenin seçtiği yöntem (`shippingMethod`: `reference`, `title`, `amount`, `taxRate`) gelir.
- **Kalemler:** `taxRate` isteğe bağlı; yeni `saveAsProduct`.
- **Müşteri:** referans gönderilmeyebilir; o zaman müşteri kaydedilmez ve kart saklanamaz. Abonelikte ve kart saklamada zorunludur. `NamedCustomer.getReference()` ve `getBillingAddress()` `null` olabilir.
- **Ödeme linki:** son 50 deneme ve `getTransactionsCount()` `retrievePaymentLinks` yanıtında her `PaymentLink` üzerindedir; `PaymentLinkDetails` yalnızca linki taşır.
- **Kayıtlı kart:** listede her kart kendi `getCustomer()`'ını taşır; `SavedCardList.getCustomer()` kalktı, varsayılan kart `defaultCard()` ile alınır. Listelenen ödemede `getSavedCard()`, kartın saklanması istendiyse saklanan kartı verir.

## Hatalar

Bütün hatalar `com.odemehub.exception.OdemehubException`'dan türer ve denetimsizdir (`RuntimeException`); tek bir `catch` hepsini yakalar.

| Hata | HTTP | Ne demek |
| --- | --- | --- |
| `ValidationException` | 422 | Gönderdiğiniz alanlar kabul edilmedi. Ödeme denenmedi. `getErrors()` alan alan söyler. |
| `NotFoundException` | 404 | Token'ıyla güncellenmek, silinmek, iade ya da iptal edilmek istenen kayıt (banka hesabı dahil) çalışma alanınızda yok. Yalnızca bu çağrılarda döner; sorgular (token, referans ya da tarihle) bulunamayan kaydı boş liste olarak döner. |
| `AuthenticationException` | 401 | API anahtarı bu çalışma alanına ait değil, imza gizli anahtarla tutmuyor ya da saatiniz kaymış. |
| `ForbiddenException` | 403 | Çalışma alanınız şu an işlem yapamıyor (ödenmemiş bakiye) ya da ucun modülü kapalı; açtırmak için bizimle iletişime geçin. |
| `RateLimitException` | 429 | Çok sık istek. `getRetryAfter()` kaç saniye beklemeniz gerektiğini söyler. |
| `SignatureException` | — | Gelen yanıtın ya da bildirimin imzası tutmadı. Geçitten geldiği kanıtlanamaz; **işleme almayın**. |
| `TransportException` | — | Geçide ulaşılamadı ya da yanıt okunamadı. Ödemenin ne olduğu belirsizdir; geçitteki kayıt asıl doğruyu söyler. |
| `UnexpectedResponseException` | diğer | Beklenmeyen bir yanıt geldi (ör. 500). `getStatus()` HTTP kodunu verir. |

```java
import com.odemehub.exception.OdemehubException;
import com.odemehub.exception.ValidationException;

try {
    client.regularPayment(payment);
} catch (ValidationException exception) {
    exception.getErrors(); // {transaction.amount=[...]}
} catch (OdemehubException exception) {
    exception.getMessage();
}
```

Ağ hatasında ödemeyi körlemesine tekrarlamayın: `TransportException` "olmadı" demek değil, "bilmiyorum" demektir. Önce `retrievePayments(RetrievePayments.byReference(...))` ile sorun.

## İmzayı elle doğrulamak

Her istek, yanıt ve webhook iki başlık taşır: imzalandığı an (`X-Timestamp`, Unix saniyesi) ve imza (`X-Signature`). İmza; an, HTTP metodu, yol ve gövdenin tam metninin satır sonuyla birleştirilip gizli anahtarla alınmış HMAC-SHA256'sıdır, küçük harf hex olarak yazılır:

```
HMAC-SHA256(apiSecret, "{timestamp}\n{METHOD}\n{path}\n{body}")
```

Yol, adresteki baştaki `/` dahil ve sorgu dizgisi hariç yoldur (`/api/{takım}/gateway/{uç}`). Bütün uçlar POST'tur. Beş dakikadan eski imza kabul edilmez. SDK bunu `com.odemehub.Signature` sınıfıyla yapar:

```java
new Signature(apiSecret).sign("POST", "/api/1000000001/gateway/regular-payment", body, timestamp);
```

Test vektörü: `secret_test` anahtarıyla, `1700000000` anında, `POST` `/api/1000000001/gateway/regular-payment` yoluna `{"a":1}` gövdesinin imzası `4d6225c9dd46837418b40dd8140d76a24cd7520d81ff3b280bf98da8da6a8771`'dir.

## Geliştirme

Maven kurulu olması gerekmez; depo Maven wrapper'ıyla gelir:

```bash
./mvnw package
```
