# Content cleanup 2026-12

Owner decisions 2026-12-11: (1) spelling-only UK answers become US spelling, ids unchanged; (2) British-vocabulary
answers stay, the EN clue says "British word" where Americans would not know the word; (3) nat-pious stays with a
neutral clue_tr, EN clue and example; (4) every example change from the EN review follow-ups (UK usage, politics,
real people/places/works, religious feasts, unneeded family/gender roles, too-hard A1 examples) is applied, and pos
errors are fixed so pos matches the example.

Follow-up owner decisions 2026-12-11: (5) card senses never switch; where a card's sense (clue_tr, example) is
British-only, sense, answer, clue_tr and example_tr stay and only the EN clue gets "(British)" / "a/the British word
for …" where an American would not use the word that way; a1-chips' EN clue takes the fries sense of its clue_tr and
example; (6) cross-level duplicates PAJAMAS, JUDGMENT, JELLY stay, place names and "lira" in examples stay, no `prep`
pos (`phrase` stays); (7) the clue_tr-only tidy-ups are done per CONTENT.md "Clue standard (TR)"; (8) a second
content-curator reviews every changed row. Names and places in examples are allowed; brands, politics and real famous
people are not (ROADMAP Phase 4 "neutralise the 162 examples" closed as won't-do).

Machine-readable list (one row per changed cell, `old` = HEAD value): `CLEANUP-2026-12.csv`.
Rows per topic: answers 8, clues 4, examples 218, pos 22, labels 9, clue_tr 12.

## answers

| id | field | old | new | why |
|---|---|---|---|---|
| a2-pyjamas | answer | PYJAMAS | PAJAMAS | US spelling (owner decision 1) |
| a2-pyjamas | example_en | Ali wears blue pyjamas at night. | Ali wears blue pajamas at night. | US spelling of the answer in the example |
| b1-judgement | answer | JUDGEMENT | JUDGMENT | US spelling (owner decision 1) |
| b1-judgement | example_en | Trust your own judgement. | Trust your own judgment. | US spelling of the answer in the example |
| nat-enamoured | answer | ENAMOURED | ENAMORED | US spelling (owner decision 1) |
| nat-enamoured | example_en | I'm not enamoured of the idea. | I'm not enamored of the idea. | US spelling of the answer in the example |
| nat-unsavoury | answer | UNSAVOURY | UNSAVORY | US spelling (owner decision 1) |
| nat-unsavoury | example_en | He mixes with some unsavoury characters. | He mixes with some unsavory characters. | US spelling of the answer in the example |

## clues

| id | field | old | new | why |
|---|---|---|---|---|
| a1-biscuit | clue_en | a small, dry, sweet cake you eat with tea | a British word for a small, dry, sweet cake you eat with tea | British word (US: cookie; US biscuit is a bread roll); label added |
| a2-dustbin | clue_en | a big can outside the house for old food and paper | a British word for a big can outside for old food and paper | British word (US: trash can); label added |
| nat-niggle | clue_en | a small worry or doubt that keeps bothering you | a British word for a small worry that keeps bothering you | British word (mainly UK); label added |
| nat-pious | clue_tr | dinine çok bağlı, sofu | dinine çok bağlı, ibadetlerini aksatmayan | neutral wording: 'sofu' can read pejorative (owner decision 3) |

## examples

| id | field | old | new | why |
|---|---|---|---|---|
| a1-america | example_en | Hollywood films are made in America. | Mert lives in America. | no cultural reference (EN-A1-04); UNCLE would leak an A1 answer |
| a1-america | example_tr | Hollywood filmleri Amerika'da çekilir. | Mert Amerika'da yaşıyor. | no cultural reference (EN-A1-04); UNCLE would leak an A1 answer |
| a1-beer | example_en | Brewers brew beer from barley and hops. | Mert drinks a beer. | A1 wording, no family role (EN-A1-05) |
| a1-beer | example_tr | Bira üreticileri birayı arpa ve şerbetçiotundan yapar. | Mert bir bira içiyor. | A1 wording, no family role (EN-A1-05) |
| a1-cafe | example_en | Selin met Ali at the cafe for an espresso. | Selin met Ali at the cafe. | A1 wording (EN-A1-04) |
| a1-cafe | example_tr | Selin espresso için Ali ile kafede buluştu. | Selin, Ali ile kafede buluştu. | A1 wording (EN-A1-04) |
| a1-cold | example_en | The Arctic is freezing cold, so explorers pack parkas. | My hands are cold. | A1 wording (EN-A1-04); WATER would leak an A1 answer |
| a1-cold | example_tr | Kuzey Kutbu dondurucu soğuk, bu yüzden kaşifler parka alır. | Ellerim soğuk. | A1 wording (EN-A1-04); WATER would leak an A1 answer |
| a1-evening | example_en | Bats emerge in the evening to hunt. | Selin reads books in the evening. | A1 wording (EN-A1-06) |
| a1-evening | example_tr | Yarasalar avlanmak için akşam çıkar. | Selin akşamları kitap okur. | A1 wording (EN-A1-06) |
| a1-exam | example_en | Mert revised for the final exam with his notes. | Mert studied for the final exam with his notes. | US 'studied' for UK 'revised' (EN-A1-07) |
| a1-february | example_en | Sweethearts swap Valentine cards in February. | Mert visits Ayşe in February. | culture-bound saint's day and above-A1 words (EN-A1-02); BIRTHDAY/BORN would leak A1 answers |
| a1-february | example_tr | Sevgililer şubatta Sevgililer Günü kartlarını birbirine verir. | Mert, şubatta Ayşe'yi ziyaret ediyor. | culture-bound saint's day and above-A1 words (EN-A1-02); BIRTHDAY/BORN would leak A1 answers |
| a1-glove | example_en | The goalkeeper wore a padded glove to save penalties. | Ali lost his glove. | A1 wording (EN-A1-03); SNOW would leak an A1 answer |
| a1-glove | example_tr | Kaleci penaltıları kurtarmak için dolgulu bir eldiven taktı. | Ali eldivenini kaybetti. | A1 wording (EN-A1-03); SNOW would leak an A1 answer |
| a1-grandparents | example_en | We spend Eid with my grandparents. | Ali calls his grandparents on Sundays. | no religious feast; 'the holidays' reads as Christmas in US English (EN-A1-08) |
| a1-grandparents | example_tr | Bayramı büyükanne ve büyükbabamla geçiriyoruz. | Ali pazar günleri büyükanne ve büyükbabasını arar. | no religious feast; 'the holidays' reads as Christmas in US English (EN-A1-08) |
| a1-holiday | example_en | We spent our Easter holiday at the seaside. | The banks are closed for the holiday. | no religious feast, US day-off sense (EN-A1-03) |
| a1-holiday | example_tr | Paskalya tatilimizi deniz kenarında geçirdik. | Tatil nedeniyle bankalar kapalı. | no religious feast, US day-off sense (EN-A1-03) |
| a1-into | example_en | She stepped into the lift. | She stepped into the elevator. | US 'elevator' (EN-A1-03) |
| a1-make | example_en | Let us make a poster. | Let's make a poster. | natural contraction (EN-A1-02) |
| a1-ninety | example_en | Mr Aksoy is ninety. | Mr. Aksoy is ninety. | US 'Mr.' (EN-A1-02) |
| a1-up | example_en | Hurry up, Ali. | Mert climbed up slowly. | direction sense to match clue_tr, not the phrasal 'hurry up' (EN-A1-04) |
| a1-up | example_tr | Çabuk ol, Ali. | Mert yavaşça yukarı tırmandı. | direction sense to match clue_tr, not the phrasal 'hurry up' (EN-A1-04) |
| a1-warm | example_en | This jumper is warm. | This blanket is warm. | UK 'jumper' removed (EN-A1-08); SWEATER/COAT would leak A1 answers |
| a1-warm | example_tr | Bu kazak sıcak tutuyor. | Bu battaniye sıcak tutuyor. | UK 'jumper' removed (EN-A1-08); SWEATER/COAT would leak A1 answers |
| a1-weekend | example_en | Ali plays chess at the weekend. | Ali plays chess on the weekend. | US 'on the weekend' (EN-A1-06); 'on weekends' would not contain the answer |
| a2-alien | example_en | The film is about an alien. | The movie is about an alien. | US 'movie' (EN-A2-04) |
| a2-alone | example_en | She lives alone in a small flat. | She lives alone in a small apartment. | US 'apartment' (EN-A2-04) |
| a2-bill | example_en | Dad asked the waiter for the bill. | Ali paid the bill at the restaurant. | US usage, restaurant sense kept so clue_tr still fits (EN-A2-04) |
| a2-bill | example_tr | Babam garsondan hesabı istedi. | Ali restoranda hesabı ödedi. | US usage, restaurant sense kept so clue_tr still fits (EN-A2-04) |
| a2-block | clue_tr | içinde çok sayıda daire olan büyük bina, blok | dört yanı sokakla çevrili bina grubu | forced by the switch to the US city-block sense |
| a2-block | example_en | He lives in the next block. | The store is one block from here. | card moved to the US city-block sense (EN-A2-02 option b) |
| a2-block | example_tr | Bir sonraki blokta oturuyor. | Mağaza buradan bir sokak ötede. | card moved to the US city-block sense (EN-A2-02 option b) |
| a2-block | clue_en | a big building with many apartments in it | the part of a city between four streets | forced by the switch to the US city-block sense |
| a2-cash | example_en | Do you pay by card or by cash? | Do you pay with a card or in cash? | US usage (EN-A2-01) |
| a2-chemistry | example_en | Chemistry is my favorite lesson. | Chemistry is my favorite class. | US 'class' (EN-A2-01) |
| a2-course | example_en | I am on an English course. | I am taking an English course. | US usage (EN-A2-02) |
| a2-exciting | example_en | The film was very exciting. | The movie was very exciting. | US 'movie' (EN-A2-06) |
| a2-fishing | example_en | My uncle goes fishing at weekends. | Ali goes fishing on weekends. | US 'on weekends', no family role (EN-A2-04) |
| a2-fishing | example_tr | Amcam hafta sonları balık avına gider. | Ali hafta sonları balığa gider. | US 'on weekends', no family role (EN-A2-04) |
| a2-horror | example_en | I do not like horror films. | I do not like horror movies. | US 'movies' (EN-A2-05) |
| a2-housework | example_en | My mother does the housework in the morning. | We do the housework on Saturday. | chore not tied to one parent (EN-A2-01) |
| a2-housework | example_tr | Annem sabahları ev işlerini yapar. | Ev işlerini cumartesi günü yaparız. | chore not tied to one parent (EN-A2-01) |
| a2-jog | example_en | Mum likes to jog in the park. | Ayşe likes to jog in the park. | UK 'Mum' and family role removed (EN-A2-05) |
| a2-jog | example_tr | Annem parkta hafif tempoyla koşmayı seviyor. | Ayşe parkta hafif tempoyla koşmayı seviyor. | UK 'Mum' and family role removed (EN-A2-05) |
| a2-ketchup | example_en | Do you want ketchup on your chips? | Do you want ketchup on your fries? | US 'fries' (EN-A2-05) |
| a2-ketchup | example_tr | Patateslerine ketçap ister misin? | Patates kızartmana ketçap ister misin? | US 'fries' (EN-A2-05) |
| a2-kettle | example_en | Put the kettle on for tea. | The kettle is boiling. | UK idiom removed (EN-A2-01); STOVE would leak an A2 answer |
| a2-kettle | example_tr | Çay için su ısıt. | Çaydanlık kaynıyor. | UK idiom removed (EN-A2-01); STOVE would leak an A2 answer |
| a2-mobile | example_en | I forgot my mobile phone. | Phones and tablets are mobile devices. | adjective sense 'easy to carry', no UK 'mobile phone' (EN-A2-02) |
| a2-mobile | example_tr | Cep telefonumu unuttum. | Telefonlar ve tabletler taşınabilir cihazlardır. | adjective sense 'easy to carry', no UK 'mobile phone' (EN-A2-02) |
| a2-modern | example_en | They live in a modern flat. | They live in a modern apartment. | US 'apartment' (EN-A2-05) |
| a2-packet | example_en | He bought a packet of biscuits. | He put a packet of sugar in his coffee. | UK 'biscuits' removed (EN-A2-04) |
| a2-packet | example_tr | Bir paket bisküvi aldı. | Kahvesine bir paket şeker koydu. | UK 'biscuits' removed (EN-A2-04) |
| a2-pin | example_en | Mum puts a pin in the cloth. | Ayşe puts a pin in the cloth. | UK 'Mum' and family role removed (EN-A2-04) |
| a2-pin | example_tr | Annem kumaşa bir toplu iğne takıyor. | Ayşe kumaşa bir toplu iğne takıyor. | UK 'Mum' and family role removed (EN-A2-04) |
| a2-poster | example_en | There is a film poster on my wall. | There is a movie poster on my wall. | US 'movie' (EN-A2-06) |
| a2-pot | example_en | Put the pot on the cooker. | The soup is in a big pot. | UK 'cooker' removed (EN-A2-02); STOVE would leak an A2 answer |
| a2-pot | example_tr | Tencereyi ocağa koy. | Çorba büyük bir tencerede. | UK 'cooker' removed (EN-A2-02); STOVE would leak an A2 answer |
| a2-pudding | example_en | Mum makes chocolate pudding. | Ali makes chocolate pudding. | UK 'Mum' and family role removed (EN-A2-09) |
| a2-pudding | example_tr | Annem çikolatalı puding yapıyor. | Ali çikolatalı puding yapıyor. | UK 'Mum' and family role removed (EN-A2-09) |
| a2-pump | example_en | Ali uses a pump for the bike tyre. | Ali uses a pump for his bike. | UK 'tyre' removed (EN-A2-06); TIRE would leak an A2 answer |
| a2-pump | example_tr | Ali bisiklet lastiği için pompa kullanıyor. | Ali bisikleti için pompa kullanıyor. | UK 'tyre' removed (EN-A2-06); TIRE would leak an A2 answer |
| a2-relaxed | example_en | Dad feels relaxed on holiday. | Ali feels relaxed after a warm bath. | UK 'on holiday' and family role removed (EN-A2-05); VACATION would leak an A2 answer |
| a2-relaxed | example_tr | Babam tatilde kendini rahat hissediyor. | Ali ılık bir banyodan sonra kendini rahat hissediyor. | UK 'on holiday' and family role removed (EN-A2-05); VACATION would leak an A2 answer |
| a2-rent | example_en | We rent a flat near the sea. | We rent an apartment near the sea. | US 'apartment' (EN-A2-02) |
| a2-sale | example_en | There is a sale at the shoe shop. | There is a sale at the shoe store. | US 'store' (EN-A2-09) |
| a2-sale | example_tr | Ayakkabı dükkânında indirim var. | Ayakkabı mağazasında indirim var. | US 'store' (EN-A2-09) |
| a2-single | example_en | I did not eat a single biscuit. | I did not eat a single grape. | UK 'biscuit' removed (EN-A2-02); COOKIE would leak an A2 answer |
| a2-single | example_tr | Tek bir bisküvi bile yemedim. | Tek bir üzüm bile yemedim. | UK 'biscuit' removed (EN-A2-02); COOKIE would leak an A2 answer |
| a2-staff | example_en | The hotel staff are friendly. | The hotel staff is friendly. | US singular agreement (EN-A2-02) |
| a2-unit | example_en | Ali reads unit 9. | Please open your book to unit 9. | natural sentence (EN-A2-01) |
| a2-unit | example_tr | Ali 9. üniteyi okuyor. | Lütfen kitabınızın 9. ünitesini açın. | natural sentence (EN-A2-01) |
| a2-unwell | example_en | Mum feels unwell today. | Ali feels unwell today. | UK 'Mum' and family role removed (EN-A2-10) |
| a2-unwell | example_tr | Annem bugün kendini iyi hissetmiyor. | Ali bugün kendini iyi hissetmiyor. | UK 'Mum' and family role removed (EN-A2-10) |
| a2-zombie | example_en | The zombie in the film is ugly. | The zombie in the movie is ugly. | US 'movie' (EN-A2-02) |
| a2-zucchini | example_en | Mum cooks zucchini for dinner. | We cook zucchini for dinner. | UK 'Mum' and family role removed (EN-A2-01) |
| a2-zucchini | example_tr | Annem akşam yemeği için kabak pişiriyor. | Akşam yemeği için kabak pişiriyoruz. | UK 'Mum' and family role removed (EN-A2-01) |
| b1-barbecue | example_en | We had a barbecue in the garden. | We had a barbecue in the yard. | US 'yard' (EN-B1-09); BACKYARD would leak a B1 answer |
| b1-biography | example_en | I am reading a biography of Atatürk. | I am reading a biography of a famous singer. | no real person (EN-B1-02) |
| b1-biography | example_tr | Atatürk'ün biyografisini okuyorum. | Ünlü bir şarkıcının biyografisini okuyorum. | no real person (EN-B1-02) |
| b1-casual | example_en | I wear casual clothes at weekends. | I wear casual clothes on weekends. | US 'on weekends' (EN-B1-pilot) |
| b1-charge | example_en | The hotel will charge you fifty euros a night. | The hotel will charge you fifty dollars a night. | US currency (EN-B1-02) |
| b1-charge | example_tr | Otel senden gecelik elli avro isteyecek. | Otel senden gecelik elli dolar isteyecek. | US currency (EN-B1-02) |
| b1-deserve | example_en | You deserve a long holiday. | You deserve a long vacation. | US 'vacation' (EN-B1-08) |
| b1-director | example_en | The director of the film is Spanish. | The director of the movie is Spanish. | US 'movie' (EN-B1-pilot) |
| b1-disabled | example_en | The building has a lift for disabled people. | The building has a ramp for disabled people. | UK 'lift' removed (EN-B1-01); ELEVATOR would leak a B1 answer |
| b1-disabled | example_tr | Binada engelli insanlar için bir asansör var. | Binada engelli insanlar için bir rampa var. | UK 'lift' removed (EN-B1-01); ELEVATOR would leak a B1 answer |
| b1-downtown | example_en | We usually go downtown at weekends. | We usually go downtown on weekends. | US 'on weekends' (EN-B1-01) |
| b1-employer | example_en | My employer gives us ten days of holiday. | My employer gives us ten days of vacation. | US 'vacation' (EN-B1-05) |
| b1-goods | example_en | The shop sells sports goods. | The store sells sporting goods. | US 'store', 'sporting goods' (EN-B1-09) |
| b1-junior | example_en | He is a junior doctor at the hospital. | She is a junior designer at the company. | UK job title 'junior doctor' removed (EN-B1-09) |
| b1-junior | example_tr | Hastanede asistan doktor olarak çalışıyor. | Şirkette kıdemsiz bir tasarımcı olarak çalışıyor. | UK job title 'junior doctor' removed (EN-B1-09) |
| b1-kennel | example_en | We built a wooden kennel for our new puppy. | We bought a kennel for our new puppy. | US sense (EN-B1-pilot) |
| b1-kennel | example_tr | Yeni yavru köpeğimiz için ahşap bir kulübe yaptık. | Yeni yavru köpeğimiz için bir kulübe aldık. | US sense (EN-B1-pilot) |
| b1-khaki | example_en | He wore khaki trousers to the picnic. | He wore khaki pants to the picnic. | US 'pants' (EN-B1-pilot) |
| b1-owe | example_en | I owe you ten pounds. | I owe you ten dollars. | US currency (EN-B1-pilot) |
| b1-owe | example_tr | Sana on pound borcum var. | Sana on dolar borcum var. | US currency (EN-B1-pilot) |
| b1-permit | example_en | The school does not permit mobile phones. | The school does not permit phones in class. | UK 'mobile phones' removed (EN-B1-09); CELL would leak a B1 answer |
| b1-permit | example_tr | Okul cep telefonlarına izin vermiyor. | Okul derslerde telefona izin vermiyor. | UK 'mobile phones' removed (EN-B1-09); CELL would leak a B1 answer |
| b1-prejudice | example_en | Prejudice against foreigners is wrong. | We must fight prejudice in our schools. | less opinion-loaded sentence (EN-B1-06) |
| b1-prejudice | example_tr | Yabancılara karşı önyargı yanlıştır. | Okullarımızda önyargıyla mücadele etmeliyiz. | less opinion-loaded sentence (EN-B1-06) |
| b1-professional | example_en | He is a professional footballer. | He is a professional soccer player. | US 'soccer player' (EN-B1-05) |
| b1-range | example_en | The shop sells a wide range of shoes. | The store sells a wide range of shoes. | US 'store' (EN-B1-10) |
| b1-recently | example_en | I have recently moved to a new flat. | I have recently moved to a new apartment. | US 'apartment' (EN-B1-08) |
| b1-reduce | example_en | The shop will reduce its prices in January. | The store will reduce its prices in January. | US 'store' (EN-B1-09) |
| b1-reduce | example_tr | Dükkân ocak ayında fiyatlarını düşürecek. | Mağaza ocak ayında fiyatlarını düşürecek. | US 'store' (EN-B1-09) |
| b1-regular | example_en | He takes regular exercise. | He gets regular exercise. | US 'gets' (EN-B1-09) |
| b1-release | example_en | They will release the film in June. | They will release the movie in June. | US 'movie' (EN-B1-04) |
| b1-suburb | example_en | They live in a quiet suburb of London. | They live in a quiet suburb of the city. | no real place (EN-B1-pilot) |
| b1-suburb | example_tr | Londra'nın sakin bir banliyösünde yaşıyorlar. | Şehrin sakin bir banliyösünde yaşıyorlar. | no real place (EN-B1-pilot) |
| b1-support | example_en | Which football team do you support? | Which team do you support? | no ambiguous 'football' (EN-B1-10) |
| b1-support | example_tr | Hangi futbol takımını tutuyorsun? | Hangi takımı tutuyorsun? | no ambiguous 'football' (EN-B1-10) |
| b1-theory | example_en | Einstein's theory changed physics. | The scientist's theory changed physics. | no real person (EN-B1-01) |
| b1-theory | example_tr | Einstein'ın kuramı fiziği değiştirdi. | Bilim insanının kuramı fiziği değiştirdi. | no real person (EN-B1-01) |
| b1-victim | example_en | The victim was taken to hospital. | The victim was taken to the hospital. | US 'to the hospital' (EN-B1-10) |
| b1-violet | example_en | The wall was painted a soft violet colour. | The wall was painted a soft violet color. | US spelling 'color' (EN-B1-07) |
| b1-wage | example_en | The wage in this shop is low. | He works for a low wage. | UK 'shop' as a workplace removed (EN-B1-02) |
| b1-wage | example_tr | Bu dükkândaki ücret düşük. | Düşük bir ücretle çalışıyor. | UK 'shop' as a workplace removed (EN-B1-02) |
| b1-worth | example_en | This old car is worth about a thousand euros. | This old car is worth about a thousand dollars. | US currency (EN-B1-01) |
| b1-worth | example_tr | Bu eski araba yaklaşık bin avro eder. | Bu eski araba yaklaşık bin dolar eder. | US currency (EN-B1-01) |
| b2-approximate | example_en | The approximate cost is fifty pounds. | The approximate cost is fifty dollars. | US currency (EN-B2-07) |
| b2-approximate | example_tr | Yaklaşık maliyet elli pound. | Yaklaşık maliyet elli dolar. | US currency (EN-B2-07) |
| b2-ask-around | example_en | I will ask around for a cheap flat. | I will ask around for a cheap apartment. | US 'apartment' (EN-B2-02) |
| b2-authority | example_en | Only the local authority can give permission. | Only the port authority can give permission. | UK 'local authority' removed (EN-B2-01); 'authorities' would not contain the answer |
| b2-authority | example_tr | Sadece yerel yönetim izin verebilir. | Sadece liman idaresi izin verebilir. | UK 'local authority' removed (EN-B2-01); 'authorities' would not contain the answer |
| b2-circumstance | example_en | Under no circumstance should you open the door. | By a lucky circumstance, a doctor was on the train. | natural singular use (EN-B2-03); 'under no circumstances' would not contain the answer |
| b2-circumstance | example_tr | Hiçbir koşulda kapıyı açmamalısın. | Şans eseri trende bir doktor vardı. | natural singular use (EN-B2-03); 'under no circumstances' would not contain the answer |
| b2-compose | example_en | Mozart began to compose at the age of five. | She began to compose songs at the age of five. | no real person (EN-B2-09) |
| b2-compose | example_tr | Mozart beş yaşında beste yapmaya başladı. | Beş yaşında şarkı bestelemeye başladı. | no real person (EN-B2-09) |
| b2-controversial | example_en | The film is very controversial. | The movie is very controversial. | US 'movie' (EN-B2-04) |
| b2-fabulous | example_en | We had a fabulous holiday. | We had a fabulous trip. | UK 'holiday' removed (EN-B2-09) |
| b2-fabulous | example_tr | Harika bir tatil geçirdik. | Harika bir gezi yaptık. | UK 'holiday' removed (EN-B2-09) |
| b2-former | example_en | He is a former footballer. | She is a former teacher. | UK 'footballer' removed (EN-B2-07) |
| b2-former | example_tr | O eski bir futbolcu. | O eski bir öğretmen. | UK 'footballer' removed (EN-B2-07) |
| b2-furnish | example_en | They plan to furnish the flat with old pieces. | They plan to furnish the apartment with old pieces. | US 'apartment' (EN-B2-09) |
| b2-gallon | example_en | The old car uses a gallon of fuel every thirty miles. | The old car gets thirty miles to the gallon. | natural US usage (EN-B2-01) |
| b2-gallon | example_tr | Eski araba her otuz milde bir galon yakıt harcıyor. | Eski araba galon başına otuz mil gidiyor. | natural US usage (EN-B2-01) |
| b2-increasingly | example_en | It is increasingly hard to find a flat. | It is increasingly hard to find an apartment. | US 'apartment' (EN-B2-04) |
| b2-instruct | example_en | The guard will instruct us what to do. | The guard will instruct us on what to do. | idiomatic 'instruct us on' (EN-B2-09) |
| b2-instruct | example_tr | Görevli bize ne yapacağımızı söyleyecek. | Görevli bize ne yapmamız gerektiğini söyleyecek. | idiomatic 'instruct us on' (EN-B2-09) |
| b2-interval | example_en | There was a short interval in the middle of the play. | There was a short interval between the two trains. | UK theater-break sense removed (EN-B2-07) |
| b2-interval | example_tr | Oyunun ortasında kısa bir ara vardı. | İki tren arasında kısa bir ara vardı. | UK theater-break sense removed (EN-B2-07) |
| b2-junction | example_en | Turn left at the next junction. | There is a gas station at the highway junction. | US usage of 'junction' (EN-B2-02) |
| b2-junction | example_tr | Bir sonraki kavşakta sola dön. | Otoyol kavşağında bir benzin istasyonu var. | US usage of 'junction' (EN-B2-02) |
| b2-keen | example_en | She is keen on learning new languages. | She is keen to learn new languages. | less UK 'keen on' (EN-B2-04) |
| b2-kidnap | example_en | Two men tried to kidnap the businessman outside his hotel. | Two men tried to kidnap a rich tourist outside the hotel. | no unneeded gendered role (EN-B2-02) |
| b2-kidnap | example_tr | İki adam iş insanını otelinin önünde kaçırmaya çalıştı. | İki adam zengin bir turisti otelin önünde kaçırmaya çalıştı. | no unneeded gendered role (EN-B2-02) |
| b2-nod-off | example_en | I might nod off during the film. | I might nod off during the movie. | US 'movie' (EN-B2-02) |
| b2-optician | example_en | The optician recommended thinner lenses because my eyesight had changed. | The optician fitted my new glasses. | US optician role: fitting glasses (EN-B2-05) |
| b2-optician | example_tr | Gözlükçü, görmem değiştiği için daha ince camlar önerdi. | Gözlükçü yeni gözlüğümü yüzüme göre ayarladı. | US optician role: fitting glasses (EN-B2-05) |
| b2-overtake | example_en | It is dangerous to overtake on a bend. | It is dangerous to overtake on a curve. | US 'curve' (EN-B2-08) |
| b2-portray | example_en | The film will portray life in the 1920s. | The movie will portray life in the 1920s. | US 'movie' (EN-B2-05) |
| b2-stand-out | example_en | Her red coat will stand out in the crowd. | Her work will stand out from the rest. | 'better' sense to separate STICK OUT (EN-B2-06) |
| b2-stand-out | example_tr | Kırmızı montu kalabalıkta göze çarpacak. | Çalışması diğerlerinden belirgin biçimde ayrılacak. | 'better' sense to separate STICK OUT (EN-B2-06) |
| b2-urge | example_en | Doctors urge everyone to get a flu shot each autumn. | Doctors urge everyone to get a flu shot every fall. | US 'fall' (EN-B2-01) |
| b2-villain | example_en | The villain in the film is both clever and cruel. | The villain in the movie is both clever and cruel. | US 'movie' (EN-B2-03) |
| b2-wrapper | example_en | Please put the candy wrapper in the bin. | Please put the candy wrapper in the trash. | UK 'bin' removed (EN-B2-08) |
| b2-wrapper | example_tr | Lütfen şeker ambalajını çöp kutusuna at. | Lütfen şeker ambalajını çöpe at. | UK 'bin' removed (EN-B2-08) |
| c1-amend | example_en | Parliament voted to amend the law. | Lawmakers voted to amend the law. | no UK institution (EN-C1-07) |
| c1-amend | example_tr | Meclis yasada değişiklik yapılması yönünde oy verdi. | Yasa koyucular yasayı değiştirmek için oy verdi. | no UK institution (EN-C1-07) |
| c1-bypass | example_en | Some drivers bypass the town by using the ring road. | Some drivers bypass the town by using the highway around it. | UK 'ring road' removed (EN-C1-05) |
| c1-dictate | example_en | The boss would dictate a letter to his secretary. | The manager will dictate a short letter. | no unneeded gender/role (EN-C1-07) |
| c1-dictate | example_tr | Patron sekreterine bir mektup yazdırırdı. | Müdür kısa bir mektup yazdıracak. | no unneeded gender/role (EN-C1-07) |
| c1-generic | example_en | He bought a generic brand of aspirin. | He bought a generic brand of pain medicine. | no trademark (EN-C1-01) |
| c1-generic | example_tr | Markasız bir aspirin aldı. | Markasız bir ağrı kesici aldı. | no trademark (EN-C1-01) |
| c1-hybrid | example_en | The car is a hybrid of petrol and electric power. | The car is a hybrid of gas and electric power. | US 'gas' (EN-C1-04) |
| c1-hypocrisy | example_en | People criticised the hypocrisy of the leaders. | People criticized the hypocrisy of the leaders. | US spelling 'criticized' (EN-C1-03) |
| c1-manipulate | example_en | Some adverts try to manipulate our feelings. | Some ads try to manipulate our feelings. | US 'ads' (EN-C1-02) |
| c1-pioneer | example_en | She was a pioneer of women's football. | She was a pioneer of women's soccer. | US 'soccer' (EN-C1-01) |
| c1-redundant | clue_tr | artık gereksiz; işine son verilmiş | artık gerek duyulmayan, fazlalık | forced by the example change (lay-off sense gone) |
| c1-redundant | example_en | Hundreds of workers were made redundant. | The new system made the old reports redundant. | UK 'made redundant' (laid off) removed (EN-C1-07) |
| c1-redundant | example_tr | Yüzlerce işçinin işine son verildi. | Yeni sistem eski raporları gereksiz kıldı. | UK 'made redundant' (laid off) removed (EN-C1-07) |
| c1-redundant | clue_en | no longer needed, like workers whose jobs are cut | no longer needed because something newer does the job | clue followed the old 'workers whose jobs are cut' example; now fits the new example |
| c1-suspend | example_en | The school may suspend the pupil for a week. | The school may suspend the student for a week. | US 'student' (EN-C1-04) |
| c1-violate | example_en | The firm will violate no safety laws. | The firm did not violate any safety laws. | natural sentence (EN-C1-06) |
| c1-violate | example_tr | Firma hiçbir güvenlik yasasını ihlal etmeyecek. | Firma hiçbir güvenlik yasasını ihlal etmedi. | natural sentence (EN-C1-06) |
| c1-wellbeing | example_en | The school cares about pupils' wellbeing. | The school cares about students' wellbeing. | US 'students' (EN-C1-03) |
| nat-badger | example_en | Don't badger your father about the trip. | Don't badger them about the trip. | no family role (EN-NAT-02) |
| nat-badger | example_tr | Gezi için babanın başının etini yeme. | Gezi için onların başının etini yeme. | no family role (EN-NAT-02) |
| nat-dejected | example_en | The dejected players left the pitch. | The dejected players left the field. | US 'field' (EN-NAT-06) |
| nat-eyesore | example_en | That old car park is an eyesore. | That old parking lot is an eyesore. | US 'parking lot' (EN-NAT-06) |
| nat-gaffe | example_en | The minister made a terrible gaffe on live TV. | The host made a terrible gaffe on live TV. | no politics (EN-NAT-05) |
| nat-gaffe | example_tr | Bakan canlı yayında korkunç bir pot kırdı. | Sunucu canlı yayında korkunç bir pot kırdı. | no politics (EN-NAT-05) |
| nat-guzzle | example_en | Big cars guzzle petrol. | Big cars guzzle gas. | US 'gas' (EN-NAT-04) |
| nat-harrowing | example_en | She told a harrowing story of the war. | She told a harrowing story of the storm. | no war (EN-NAT-02) |
| nat-harrowing | example_tr | Savaşla ilgili tüyler ürpertici bir hikâye anlattı. | Fırtınayla ilgili tüyler ürpertici bir hikâye anlattı. | no war (EN-NAT-02) |
| nat-hedonism | example_en | Their holiday was pure hedonism. | Their vacation was pure hedonism. | US 'vacation' (EN-NAT-01) |
| nat-insolent | example_en | The insolent pupil laughed at the teacher. | The insolent student laughed at the teacher. | US 'student' (EN-NAT-05) |
| nat-loathe | example_en | I loathe having to wait in queues. | I loathe waiting in line. | US 'wait in line' (EN-NAT-04) |
| nat-maverick | example_en | The new senator is a political maverick. | She is a maverick in the fashion world. | no politics (EN-NAT-04) |
| nat-maverick | example_tr | Yeni senatör siyasette kendi bildiğini yapan aykırı biri. | Moda dünyasında kendi bildiğini yapan aykırı biri. | no politics (EN-NAT-04) |
| nat-morose | example_en | He has been morose since his wife left. | He has been morose since he lost his job. | no family role (EN-NAT-01) |
| nat-morose | example_tr | Karısı gittiğinden beri suskun ve somurtkan. | İşini kaybettiğinden beri suskun ve somurtkan. | no family role (EN-NAT-01) |
| nat-muzzle | example_en | The regime tried to muzzle the press. | The company tried to muzzle its critics. | no politics (EN-NAT-01) |
| nat-muzzle | example_tr | Rejim basını susturmaya çalıştı. | Şirket eleştirmenlerini susturmaya çalıştı. | no politics (EN-NAT-01) |
| nat-pander | example_en | Politicians often pander to voters' fears. | The host tends to pander to the audience. | no politics (EN-NAT-01); fits the clue's 'tell people what they want to hear' |
| nat-pander | example_tr | Siyasetçiler çoğu zaman seçmenlerin korkularına yaranmaya çalışır. | Sunucu seyirciye yaranmaya meyillidir. | no politics (EN-NAT-01); fits the clue's 'tell people what they want to hear' |
| nat-pious | example_en | Her grandmother was a pious woman. | They led a quiet and pious life. | neutral subject, no family/gender role (owner decision 3) |
| nat-pious | example_tr | Büyükannesi dinine çok bağlı bir kadındı. | Sakin ve dindar bir hayat sürdüler. | neutral subject, no family/gender role (owner decision 3) |
| nat-quibble | example_en | Let's not quibble over a few pounds. | Let's not quibble over a few dollars. | US currency (EN-NAT-03) |
| nat-quibble | example_tr | Birkaç sterlin için tartışmayalım. | Birkaç dolar için tartışmayalım. | US currency (EN-NAT-03) |
| nat-sacrosanct | example_en | My Sunday lie-in is sacrosanct. | Sleeping in on Sunday is sacrosanct to me. | UK 'lie-in' removed (EN-NAT-06) |
| nat-sacrosanct | example_tr | Pazar sabahı geç kalkmam dokunulmaz. | Pazar sabahı geç kalkmak benim için dokunulmazdır. | UK 'lie-in' removed (EN-NAT-06) |
| nat-soliloquy | example_en | Hamlet's soliloquy is famous. | The actor's soliloquy lasted ten minutes. | no literary character (EN-NAT-04) |
| nat-soliloquy | example_tr | Hamlet'in sahnede kendi kendine konuşması ünlüdür. | Oyuncunun sahnede kendi kendine konuşması on dakika sürdü. | no literary character (EN-NAT-04) |
| nat-staunch | example_en | He is a staunch supporter of the party. | He is a staunch supporter of the local team. | no politics (EN-NAT-04) |
| nat-staunch | example_tr | Partinin sadık ve sarsılmaz bir destekçisi. | Yerel takımın sadık ve sarsılmaz bir destekçisi. | no politics (EN-NAT-04) |
| nat-tryst | example_en | They arranged a secret tryst in Paris. | They arranged a secret tryst by the lake. | no real place (EN-NAT-01) |
| nat-tryst | example_tr | Paris'te gizli bir buluşma ayarladılar. | Göl kenarında gizli bir buluşma ayarladılar. | no real place (EN-NAT-01) |
| nat-venerate | clue_tr | (bilge, aziz) büyük saygıyla yüceltmek | (bilge kişi) büyük saygıyla yüceltmek | forced by the example change (no longer about a saint) |
| nat-venerate | example_en | Villagers still venerate the old saint. | Villagers still venerate the old healer. | no religious figure (EN-NAT-01) |
| nat-venerate | example_tr | Köylüler yaşlı azizi hâlâ büyük saygıyla yüceltiyor. | Köylüler yaşlı şifacıya hâlâ derin saygı duyuyor. | no religious figure (EN-NAT-01) |
| nat-vexed | example_en | Immigration is a vexed issue. | Parking is a vexed issue in our town. | no politics (EN-NAT-02) |
| nat-vexed | example_tr | Göç, yıllardır tartışılıp çözülemeyen bir konu. | Park yeri, kasabamızda yıllardır çözülemeyen tartışmalı bir konu. | no politics (EN-NAT-02) |
| nat-vitriolic | example_en | He wrote a vitriolic attack on the government. | He wrote a vitriolic review of the novel. | no politics (EN-NAT-01) |
| nat-vitriolic | example_tr | Hükümete karşı zehir zemberek bir yazı yazdı. | Roman hakkında zehir zemberek bir eleştiri yazdı. | no politics (EN-NAT-01) |

## pos

| id | field | old | new | why |
|---|---|---|---|---|
| a1-blue | example_en | Ali painted the fence a bright blue. | Ali's eyes are blue. | example now uses BLUE as an adjective to match pos adj (EN-A1-06) |
| a1-blue | example_tr | Ali çiti parlak maviye boyadı. | Ali'nin gözleri mavi. | example now uses BLUE as an adjective to match pos adj (EN-A1-06) |
| a1-eleven | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-fifteen | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-five | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-four | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-hundred | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-million | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-nine | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-right | example_en | The stadium is on the right. | Ali turned right. | example now uses RIGHT as an adverb to match pos adv (EN-A1-03) |
| a1-right | example_tr | Stadyum sağda. | Ali sağa döndü. | example now uses RIGHT as an adverb to match pos adv (EN-A1-03) |
| a1-sixteen | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-thirty | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-three | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-two | pos | noun | adj | example uses the number before a noun; A1 number cards used this way are adj (EN-A1-05, level-wide) |
| a1-where | pos | phrase | adv | question adverb; follow-up EN-A1-02 |
| a2-nod | example_en | Ali gives a nod and smiles. | Ali and Ayşe nod and smile. | example now uses NOD as a verb to match pos verb (EN-A2-01) |
| a2-nod | example_tr | Ali başını sallayıp gülümsüyor. | Ali ile Ayşe başlarını sallayıp gülümsüyor. | example now uses NOD as a verb to match pos verb (EN-A2-01) |
| b1-turquoise | example_en | The water near the island was a bright turquoise. | The water near the island was bright turquoise. | example now uses TURQUOISE as an adjective to match pos adj (EN-B1-05) |
| b1-turquoise | example_tr | Adanın yakınındaki su parlak bir turkuaz renkteydi. | Adanın yakınındaki su parlak turkuazdı. | example now uses TURQUOISE as an adjective to match pos adj (EN-B1-05) |
| b1-waltz | example_en | They learned to waltz before their wedding. | They danced a waltz at their wedding. | example now uses WALTZ as a noun to match pos noun (EN-B1-09) |
| b1-waltz | example_tr | Düğünlerinden önce vals yapmayı öğrendiler. | Düğünlerinde vals yaptılar. | example now uses WALTZ as a noun to match pos noun (EN-B1-09) |

## labels

Owner decision 5. EN clue only; answer, clue_tr and example unchanged. All ≤ 60 chars.

| id | field | old | new | why |
|---|---|---|---|---|
| a1-chips | clue_en | thin, dry pieces of potato cooked in hot oil | the British word for long pieces of potato cooked in hot oil | EN clue takes the fries sense of clue_tr/example; British word (US: fries) (owner decision 5) |
| a1-toilet | clue_en | a small room with a bowl you sit on | the British word for a small room with a bowl you sit on | room sense is British (US: restroom, bathroom); label added (owner decision 5) |
| a2-cough | clue_en | to make a short sound with air from your mouth when ill | to push air out of your mouth with a short, hard sound | drop UK-leaning "when ill"; same sense (owner decision 5) |
| a2-transport | clue_en | a way of moving people or things from place to place | the British word for a way of moving people or things | British word (US: transportation); label added (owner decision 5) |
| b1-keeper | clue_en | the player who stands in the goal and tries to stop the ball | a British word for the player in the goal who stops the ball | British word (US: goalie); label added (owner decision 5) |
| b2-scheme | clue_en | an official plan to do something, run by a city or a group | a British word for an official plan run by a city or group | official-plan sense is British (US scheme = dishonest plan); label added (owner decision 5) |
| b2-top-up | clue_en | to add money to a phone or card so you can still use it | to add money to a phone or card so you can use it (British) | British phrasal verb (US: add money, reload); label added (owner decision 5) |
| b2-turnover | clue_en | the total money a company gets from sales in a year | a British word for a company's total sales in a year | sales sense is British (US: revenue); label added (owner decision 5) |
| b2-write-off | clue_en | to decide that something is too damaged to be worth fixing | to decide a car is too damaged to be worth fixing (British) | car sense is British (US: total); label added, clue names the car of the example (owner decision 5) |

Checked, no label: b2-head-off (leaving sense is everyday US English too; the review rejected the draft "(British)"),
a1-pound (the currency has the same name in US English; the clue already fixes the sense). Already labelled, kept:
b1-revise, b1-nursery, a1-jelly, a2-jelly.

## clue_tr

Owner decision 7 (CONTENT.md "Clue standard (TR)"). a1-chips: its clue_tr already gives the fries sense that decision
5 keeps, so the "patates cipsi" fix of EN-A1-03 is dropped and clue_tr is unchanged. a2-yard: example_tr changed with
the clue (review finding: "avlu" is a paved courtyard, the US yard is a "bahçe"). b1-shame ends on the generic head
"durum" (clue_scan C3, advisory): the natural head for "It is a shame …", kept after review.

| id | field | old | new | why |
|---|---|---|---|---|
| a1-centre | clue_tr | bir yerin tam orta kısmı | şehrin en kalabalık orta bölgesi | clue_tr now the city-center sense of the example and EN clue (EN-A1-06; owner decision 7) |
| a1-healthy | clue_tr | hasta olmayan, sağlığı yerinde | sağlığa yararlı, vücuda iyi gelen | clue_tr now the "good for you" sense of the example (EN-A1-05; owner decision 7) |
| a1-pasta | clue_tr | İtalyan usulü haşlanan hamur yemeği | suda haşlanan hamur yemeği | clue_tr no longer names a country (EN-A1-07; owner decision 7) |
| a2-yard | clue_tr | evin yanındaki taş döşeli açık alan | evin yanındaki, çoğu zaman çimenli açık alan | clue_tr and example_tr now the US grass-yard sense (EN-A2-03; owner decision 7; example_tr from the review) |
| a2-yard | example_tr | Avlumuz çok küçük. | Bahçemiz çok küçük. | clue_tr and example_tr now the US grass-yard sense (EN-A2-03; owner decision 7; example_tr from the review) |
| b1-bother | clue_tr | rahatsız etmek veya zahmete girmek | birini rahatsız etmek | clue_tr keeps only the sense of the example (EN-B1-03; owner decision 7) |
| b1-innocent | clue_tr | suçsuz; saf | suçsuz, suç işlememiş olan | clue_tr keeps only the sense of the example (EN-B1-03; owner decision 7) |
| b1-release | clue_tr | serbest bırakmak veya yayımlamak | yeni film ya da şarkıyı yayımlamak | clue_tr keeps only the sense of the example (EN-B1-04; owner decision 7) |
| b1-shame | clue_tr | utanç; yazık | yazık denecek üzücü durum | clue_tr keeps only the "pity" sense of the example (owner decision 7) |
| b2-appeal | clue_tr | bir şeyin çekiciliği; yardım çağrısı | bir şeyin çekiciliği, ilgi çekme gücü | clue_tr keeps only the attraction sense of the example (EN-B2-06; owner decision 7) |
| b2-umpire | clue_tr | tenis ve kriket maçını yöneten hakem | tenis maçını yüksek sandalyeden yöneten hakem | clue_tr names tennis only, like the EN clue (EN-B2-05; owner decision 7) |
| b2-urge | clue_tr | fiil: birine bir şey yapması için ısrarla yüklenmek | birini bir şey yapmaya ısrarla çağırmak | stray "fiil:" prefix removed (EN-B2-01; owner decision 7) |

## Other UK spelling variants found (unchanged)

Scan of every answer in `content/cards/*/*.csv` for spelling-only UK forms (-our, -re, -ise/-yse, -ogue, -ence/-ense,
doubled l, -e- forms, axe, ae/oe, and a list of known pairs). Listed only; no change made.

| id | answer | US form | note |
|---|---|---|---|
| a2-axe | AXE | AX | AX (2 letters) is allowed and keeps X as CONTAINS; shorter X word changes the wheel. |
| a2-omelette | OMELETTE | OMELET | O-STARTS stays valid (6 letters). |
| b1-dialogue | DIALOGUE | DIALOG | DIALOGUE is also standard in US English; DIALOG is mostly computing. Low priority. |
| c1-sizeable | SIZEABLE | SIZABLE | Z stays CONTAINS (7 letters). |
| c1-aesthetic | AESTHETIC | ESTHETIC | AESTHETIC is the usual US spelling too; listed for completeness only. |
| c1-wellbeing | WELLBEING | WELL-BEING (US) | The app cannot show a hyphen; WELL BEING or keep. |

`nat-meagre` checked: answer MEAGER, `example_en` "He lives on a meager pension." and the EN clue are US already; nothing changed.
No other spelling-only UK answer found (the -ise/-our/-re hits such as ADVERTISE, SURPRISE, DETOUR, MEDIOCRE, MACABRE,
BIZARRE are the US forms as well).

## British-word labels checked

Already labelled, kept: a1-cooker, a1-flat, a1-trousers, a1-jelly, a1-lorry, a1-mum, a2-takeaway, a2-underground,
a2-trainer, a2-lift, a2-torch, a2-queue, a2-zebra-crossing, a2-jelly, a2-jumper, a2-post, a2-tin, a2-rubbish,
a2-caravan, a2-mark, a2-tap, b1-motorway, b1-nursery, b1-revise, c1-timescale, c1-envisage.

Label added: a1-biscuit (US: cookie; a US "biscuit" is a soft bread roll), a2-dustbin (US: trash can), nat-niggle
(mainly British).

No label (US word differs, but Americans know the British word, or the clue already fixes the sense): a1-football,
a1-motorbike, a1-holiday, a1-film, a1-autumn, a1-garden, a1-shop,
a1-cupboard, a1-cinema, a2-bin, a2-bookshop, a2-footballer, a2-postman, a2-pupil, a2-jug, a2-packet, a2-parcel,
a2-kettle, a2-wardrobe, a2-seaside, a2-railway, a2-timetable, a2-primary, a2-hall, a2-pudding, b1-booking,
b1-leaflet, b1-litter, b2-overdraft, c1-hooligan,
nat-underhand, nat-shambles. Label added later the same day (owner decision 5): a1-chips, a1-toilet (see "labels").
Reviewer check 2026-12-11: no label for a2-footballer and a2-primary either
(Americans know the words; the clues already pin the sense).

## Closed by owner decisions 5–8 (2026-12-11)

- **pos `prep`:** no new value; a1-about, a1-between, a1-into, b1-despite, a2-towards stay `phrase`, a1-plus stays
  `noun` (decision 6).
- **Number cards:** pos as listed above; "lira" (a1-fifteen, a1-fifty), the church bell (a1-eleven) and "Grandpa Ali"
  (a1-eighty) stay (decision 6: names and places allowed).
- **Examples kept:** a1-film, a1-toilet, a2-transport, a2-weak, a2-cough (EN clue fixed instead, see "labels"),
  b1-guarantee, b1-support, a2-return (Rome stays, decision 6).
- **Card senses kept (decision 5):** b2-write-off, b2-scheme, b2-turnover, b2-top-up, b1-keeper, a1-chips, a1-toilet,
  a2-transport labelled; b2-head-off, b1-revise, b1-nursery, a1-pound, a1-jelly, a2-jelly unchanged (see "labels").
- **clue_tr tidy-ups:** done (see "clue_tr").
- **Answer swaps for British words:** none; the answers stay and the label check above covers them (decision 5).
- **Cross-level duplicates:** a1-jelly/a2-jelly and b1-judgement/b2-judgment (JUDGMENT) stay; PAJAMAS stays (decision 6).
- **ROADMAP Phase 4** "neutralise the 162 examples with Turkish names/places": won't-do (decision 6).

## Closed by owner decisions 9 (2026-12-11)

The former "Still open" list is closed; nothing is open.

- **Spelling variants:** a2-axe (AXE), a2-omelette (OMELETTE), c1-sizeable (SIZEABLE) stay: valid US spellings.
- **Alternative answers:** a1-great (GRAND), a2-terrible (HORRIBLE), a2-anyway (ANYHOW), b1-mainly (MOSTLY), b2-hold-on
  (HANG ON), b2-head-off (HEAD OUT), b2-stand-out (STICK OUT), b2-uncover (UNEARTH), b2-unite (UNIFY), b2-crop-up
  (COME UP), b2-shareholder (STOCKHOLDER) stay: the letter keys force the answer.
- **A1/A2 overlap answers** (INSECT, UNHAPPY, PLUS, OIL, OWN, VIOLIN, LUCKY, FIX, SUIT and the A2 ids of EN-A2-03 …
  EN-A2-09) stay.
- **Religion cards** a1-christmas, a2-mosque, a2-church, b1-temple and the brand card a2-jeep stay with neutral clues.
- **nat-illicit:** EN clue no longer names marriage ("not allowed by law or by social rules, and often kept secret";
  `en_pilot.py check`: no findings, exit 0). `contentVersion` 44 → 45.
- **b1-recognise (answer RELY):** deliberate legacy id reuse, no card missing. Commit 4204be73 (2026-10-17, second
  pass) changed RECOGNISE to RELY because the US spelling RECOGNIZE duplicated b2-recognize; the id stayed because user
  progress is keyed by card id (same as a1-rubber → RING, a2-fireman → FLAG, a2-cheque → QUILT;
  `SPELLING-changes.md`). RECOGNIZE is played as b2-recognize.
- **No action:** a2-sailor (wider sense), c1-hinder/c1-hamper overlap, c1-excerpt, c1-compel, b2-no-brainer spelling,
  b1-wallpaper category, b1-cigarette tag, legacy/UK-spelled ids (a1-rubber, a2-fireman, a1-kilometre and
  c1-mobilise renames; other UK-spelled ids are internal keys).

## Checks

- `python tools/content-qa/en_pilot.py --pilot <scratch> check --lang en --ids <all touched ids>`: no findings, exit 0.
- `python tools/content-qa/qa.py`: 0 errors, 314 warnings, same output as before the change.
- Script check on every changed example: contains its answer as a whole word, no other answer of the same level
  (base + exam-pack cards, `leak-exempt.txt` honoured), STARTS/CONTAINS still valid for the four new answers.
- Replay of this CSV topic by topic onto HEAD reproduces the edited files byte for byte.
- Follow-up (decisions 5–8): `en_pilot.py check` on the 20 touched ids: no findings, exit 0; `qa.py` 0 errors, 314
  warnings (unchanged); `clue_scan.py`: no new C1/C2; content-compiler 0 errors, EN 5033/5033, TR full; second
  content-curator review of all 21 cells: 18 OK, 3 findings applied (b2-head-off label dropped, b1-shame head noun,
  a2-yard example_tr). `contentVersion` 43 → 44.
