package com.mashrafe.mygamingapp;
import java.util.*;
/** Built-in verified common-fact quiz questions (Bangla + English). Correct answer is stored first; game shuffles options. */
public class QuizData{
 public static class Q{public String catBn,catEn,qBn,qEn;public String[] bn,en;Q(String a,String b,String c,String d,String[] e,String[] f){catBn=a;catEn=b;qBn=c;qEn=d;bn=e;en=f;}}
 public static final List<Q> ALL=new ArrayList<>();
 private static void q(String a,String b,String c,String d,String[] e,String[] f){ALL.add(new Q(a,b,c,d,e,f));}
 static{
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের রাজধানী কোনটি?","What is the capital of Bangladesh?",new String[]{"ঢাকা","চট্টগ্রাম","খুলনা","রাজশাহী"},new String[]{"Dhaka","Chattogram","Khulna","Rajshahi"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের স্বাধীনতা দিবস কবে?","When is Bangladesh Independence Day?",new String[]{"২৬ মার্চ","১৬ ডিসেম্বর","২১ ফেব্রুয়ারি","১ বৈশাখ"},new String[]{"26 March","16 December","21 February","1 Boishakh"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের বিজয় দিবস কবে?","When is Victory Day of Bangladesh?",new String[]{"১৬ ডিসেম্বর","২৬ মার্চ","১৫ আগস্ট","২১ ফেব্রুয়ারি"},new String[]{"16 December","26 March","15 August","21 February"});
  q("বাংলাদেশ","Bangladesh","ভাষা আন্দোলন কোন সালে হয়েছিল?","In which year was the Language Movement?",new String[]{"১৯৫২","১৯৪৭","১৯৬৯","১৯৭১"},new String[]{"1952","1947","1969","1971"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের জাতীয় কবি কে?","Who is the national poet of Bangladesh?",new String[]{"কাজী নজরুল ইসলাম","রবীন্দ্রনাথ ঠাকুর","জসীমউদ্দীন","সুকান্ত ভট্টাচার্য"},new String[]{"Kazi Nazrul Islam","Rabindranath Tagore","Jasimuddin","Sukanta Bhattacharya"});
  q("বাংলাদেশ","Bangladesh","‘আমার সোনার বাংলা’ কে লিখেছেন?","Who wrote 'Amar Shonar Bangla'?",new String[]{"রবীন্দ্রনাথ ঠাকুর","কাজী নজরুল ইসলাম","দ্বিজেন্দ্রলাল রায়","অতুলপ্রসাদ সেন"},new String[]{"Rabindranath Tagore","Kazi Nazrul Islam","Dwijendralal Ray","Atulprasad Sen"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের জাতীয় পাখি কোনটি?","What is the national bird of Bangladesh?",new String[]{"দোয়েল","কাক","শালিক","ময়না"},new String[]{"Doyel (magpie-robin)","Crow","Myna","Parrot"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের জাতীয় ফুল কোনটি?","What is the national flower of Bangladesh?",new String[]{"শাপলা","গোলাপ","জবা","সূর্যমুখী"},new String[]{"Shapla (water lily)","Rose","Hibiscus","Sunflower"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের মুদ্রার নাম কী?","What is the currency of Bangladesh?",new String[]{"টাকা","রুপি","ডলার","দিনার"},new String[]{"Taka","Rupee","Dollar","Dinar"});
  q("বাংলাদেশ","Bangladesh","কক্সবাজার কীসের জন্য বিখ্যাত?","Cox's Bazar is famous for what?",new String[]{"দীর্ঘ সমুদ্রসৈকত","পাহাড়","মরুভূমি","বরফ"},new String[]{"Long sea beach","Mountains","Desert","Snow"});
  q("বাংলাদেশ","Bangladesh","সুন্দরবন কী ধরনের বন?","What type of forest is the Sundarbans?",new String[]{"ম্যানগ্রোভ বন","মরু বন","পাইন বন","বাঁশ বন"},new String[]{"Mangrove forest","Desert forest","Pine forest","Bamboo forest"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের প্রথম প্রধানমন্ত্রী কে ছিলেন?","Who was the first Prime Minister of Bangladesh?",new String[]{"তাজউদ্দীন আহমদ","শেখ মুজিবুর রহমান","এম মনসুর আলী","খন্দকার মোশতাক"},new String[]{"Tajuddin Ahmad","Sheikh Mujibur Rahman","M Mansur Ali","Khondaker Mostaq"});
  q("বাংলাদেশ","Bangladesh","ঢাকার পাশ দিয়ে কোন নদী বয়ে গেছে?","Which river flows beside Dhaka?",new String[]{"বুড়িগঙ্গা","পদ্মা","যমুনা","মেঘনা"},new String[]{"Buriganga","Padma","Jamuna","Meghna"});
  q("বাংলাদেশ","Bangladesh","পদ্মা সেতু কোন সালে উদ্বোধন হয়?","In which year was Padma Bridge inaugurated?",new String[]{"২০২২","২০১৮","২০২০","২০২৪"},new String[]{"2022","2018","2020","2024"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশ জাতিসংঘের সদস্য হয় কোন সালে?","Bangladesh joined the UN in which year?",new String[]{"১৯৭৪","১৯৭১","১৯৭২","১৯৮০"},new String[]{"1974","1971","1972","1980"});
  q("বিশ্ব","World","জাপানের রাজধানী কোনটি?","What is the capital of Japan?",new String[]{"টোকিও","কিয়োটো","ওসাকা","নাগোয়া"},new String[]{"Tokyo","Kyoto","Osaka","Nagoya"});
  q("বিশ্ব","World","ফ্রান্সের রাজধানী কোনটি?","What is the capital of France?",new String[]{"প্যারিস","লন্ডন","রোম","বার্লিন"},new String[]{"Paris","London","Rome","Berlin"});
  q("বিশ্ব","World","অস্ট্রেলিয়ার রাজধানী কোনটি?","What is the capital of Australia?",new String[]{"ক্যানবেরা","সিডনি","মেলবোর্ন","পার্থ"},new String[]{"Canberra","Sydney","Melbourne","Perth"});
  q("বিশ্ব","World","কানাডার রাজধানী কোনটি?","What is the capital of Canada?",new String[]{"অটোয়া","টরন্টো","ভ্যাঙ্কুভার","মন্ট্রিয়ল"},new String[]{"Ottawa","Toronto","Vancouver","Montreal"});
  q("বিশ্ব","World","বিশ্বের সবচেয়ে বড় মহাসাগর কোনটি?","Which is the largest ocean?",new String[]{"প্রশান্ত মহাসাগর","আটলান্টিক","ভারত মহাসাগর","আর্কটিক"},new String[]{"Pacific Ocean","Atlantic","Indian Ocean","Arctic"});
  q("বিশ্ব","World","বিশ্বের সবচেয়ে বড় দেশ (আয়তনে) কোনটি?","Largest country by area?",new String[]{"রাশিয়া","চীন","কানাডা","যুক্তরাষ্ট্র"},new String[]{"Russia","China","Canada","USA"});
  q("বিশ্ব","World","বিশ্বের সবচেয়ে ছোট দেশ কোনটি?","Smallest country in the world?",new String[]{"ভ্যাটিকান সিটি","মোনাকো","মালদ্বীপ","সিঙ্গাপুর"},new String[]{"Vatican City","Monaco","Maldives","Singapore"});
  q("বিশ্ব","World","মাউন্ট এভারেস্ট কোন পর্বতমালায়?","Mount Everest is in which range?",new String[]{"হিমালয়","আল্পস","আন্দিজ","রকি"},new String[]{"Himalayas","Alps","Andes","Rockies"});
  q("বিশ্ব","World","সাহারা কী?","What is the Sahara?",new String[]{"উষ্ণ মরুভূমি","নদী","পাহাড়","হ্রদ"},new String[]{"Hot desert","River","Mountain","Lake"});
  q("বিশ্ব","World","আমাজন বন কোন মহাদেশে?","Amazon rainforest is in which continent?",new String[]{"দক্ষিণ আমেরিকা","আফ্রিকা","এশিয়া","ইউরোপ"},new String[]{"South America","Africa","Asia","Europe"});
  q("বিশ্ব","World","মিশরের রাজধানী কোনটি?","What is the capital of Egypt?",new String[]{"কায়রো","আলেকজান্দ্রিয়া","গিজা","লুক্সর"},new String[]{"Cairo","Alexandria","Giza","Luxor"});
  q("বিশ্ব","World","জাপানের মুদ্রা কোনটি?","Currency of Japan?",new String[]{"ইয়েন","ওন","ইউয়ান","রুপি"},new String[]{"Yen","Won","Yuan","Rupee"});
  q("বিশ্ব","World","SAARC-এর সদর দপ্তর কোথায়?","Where is SAARC headquarters?",new String[]{"কাঠমান্ডু","ঢাকা","দিল্লি","কলম্বো"},new String[]{"Kathmandu","Dhaka","Delhi","Colombo"});
  q("বিজ্ঞান","Science","পানির রাসায়নিক সংকেত কোনটি?","Chemical formula of water?",new String[]{"H2O","CO2","O2","NaCl"},new String[]{"H2O","CO2","O2","NaCl"});
  q("বিজ্ঞান","Science","সূর্য কী?","What is the Sun?",new String[]{"একটি নক্ষত্র","গ্রহ","উপগ্রহ","ধূমকেতু"},new String[]{"A star","A planet","A satellite","A comet"});
  q("বিজ্ঞান","Science","সূর্য থেকে পৃথিবী কত নম্বর গ্রহ?","Earth is which planet from the Sun?",new String[]{"তৃতীয়","প্রথম","দ্বিতীয়","চতুর্থ"},new String[]{"Third","First","Second","Fourth"});
  q("বিজ্ঞান","Science","চাঁদ পৃথিবীর কী?","The Moon is Earth's what?",new String[]{"প্রাকৃতিক উপগ্রহ","গ্রহ","নক্ষত্র","গ্রহাণু"},new String[]{"Natural satellite","Planet","Star","Asteroid"});
  q("বিজ্ঞান","Science","আমরা শ্বাসে প্রধানত কোন গ্যাস নিই?","Which gas do we mainly breathe in?",new String[]{"অক্সিজেন","কার্বন ডাই-অক্সাইড","নাইট্রোজেন","হাইড্রোজেন"},new String[]{"Oxygen","Carbon dioxide","Nitrogen","Hydrogen"});
  q("বিজ্ঞান","Science","সমুদ্রপৃষ্ঠে পানি কত ডিগ্রি সেলসিয়াসে ফোটে?","Water boils at sea level at?",new String[]{"১০০°C","৫০°C","৮০°C","১২০°C"},new String[]{"100°C","50°C","80°C","120°C"});
  q("বিজ্ঞান","Science","মাধ্যাকর্ষণ সূত্রের জন্য বিখ্যাত বিজ্ঞানী কে?","Scientist famous for gravitation law?",new String[]{"আইজ্যাক নিউটন","আলবার্ট আইনস্টাইন","গ্যালিলিও","ডারউইন"},new String[]{"Isaac Newton","Albert Einstein","Galileo","Darwin"});
  q("বিজ্ঞান","Science","প্রাপ্তবয়স্ক মানুষের শরীরে হাড় কয়টি?","How many bones in an adult human?",new String[]{"২০৬","১০৬","৩০৬","৪০৬"},new String[]{"206","106","306","406"});
  q("বিজ্ঞান","Science","মানুষের হৃৎপিণ্ডে প্রকোষ্ঠ কয়টি?","How many chambers in human heart?",new String[]{"৪","২","৩","৫"},new String[]{"4","2","3","5"});
  q("বিজ্ঞান","Science","গাছ খাবার তৈরি করে কোন প্রক্রিয়ায়?","Plants make food by which process?",new String[]{"সালোকসংশ্লেষণ","শ্বসন","বাষ্পীভবন","ঘনীভবন"},new String[]{"Photosynthesis","Respiration","Evaporation","Condensation"});
  q("বিজ্ঞান","Science","আলোর গতি প্রায় কত?","Speed of light is about?",new String[]{"৩ লক্ষ কিমি/সেকেন্ড","৩ হাজার কিমি/সেকেন্ড","৩০ লক্ষ কিমি/সেকেন্ড","৩০০ কিমি/সেকেন্ড"},new String[]{"300,000 km/s","3,000 km/s","3,000,000 km/s","300 km/s"});
  q("বিজ্ঞান","Science","পেনিসিলিন আবিষ্কার করেন কে?","Who discovered penicillin?",new String[]{"আলেকজান্ডার ফ্লেমিং","লুই পাস্তুর","জেনার","রন্টজেন"},new String[]{"Alexander Fleming","Louis Pasteur","Jenner","Röntgen"});
  q("খেলা","Sports","ফুটবল দলে মাঠে কয়জন খেলোয়াড় থাকে?","Players per football team on field?",new String[]{"১১","৯","১০","১২"},new String[]{"11","9","10","12"});
  q("খেলা","Sports","ক্রিকেট ODI ম্যাচে প্রতি দল কত ওভার খেলে?","Overs per side in ODI cricket?",new String[]{"৫০","২০","৪০","৬০"},new String[]{"50","20","40","60"});
  q("খেলা","Sports","অলিম্পিক কত বছর পরপর হয়?","Olympics are held every how many years?",new String[]{"৪ বছর","২ বছর","৩ বছর","৫ বছর"},new String[]{"4 years","2 years","3 years","5 years"});
  q("খেলা","Sports","দাবা বোর্ডে ঘর কয়টি?","How many squares on a chessboard?",new String[]{"৬৪","৩৬","৪৯","৮১"},new String[]{"64","36","49","81"});
  q("খেলা","Sports","বাংলাদেশ ক্রিকেট দলের ডাকনাম কী?","Nickname of Bangladesh cricket team?",new String[]{"টাইগার্স","লায়ন্স","ইগলস","শার্কস"},new String[]{"Tigers","Lions","Eagles","Sharks"});
  q("খেলা","Sports","ব্যাডমিন্টনে কী দিয়ে খেলা হয়?","Badminton is played with a?",new String[]{"শাটলকক","বল","ডিস্ক","পাক"},new String[]{"Shuttlecock","Ball","Disc","Puck"});
  q("ইতিহাস","History","দ্বিতীয় বিশ্বযুদ্ধ শেষ হয় কোন সালে?","World War II ended in?",new String[]{"১৯৪৫","১৯৩৯","১৯৪১","১৯৫০"},new String[]{"1945","1939","1941","1950"});
  q("ইতিহাস","History","চাঁদে প্রথম পা রাখেন কে?","First person on the Moon?",new String[]{"নিল আর্মস্ট্রং","ইউরি গ্যাগারিন","বাজ অলড্রিন","মাইকেল কলিন্স"},new String[]{"Neil Armstrong","Yuri Gagarin","Buzz Aldrin","Michael Collins"});
  q("ইতিহাস","History","প্রথম মানুষ মহাকাশে যান কে?","First human in space?",new String[]{"ইউরি গ্যাগারিন","নিল আর্মস্ট্রং","জন গ্লেন","ভ্যালেন্টিনা তেরেশকোভা"},new String[]{"Yuri Gagarin","Neil Armstrong","John Glenn","Valentina Tereshkova"});
  q("সাহিত্য","Literature","রবীন্দ্রনাথ ঠাকুর নোবেল পান কোন সালে?","Tagore won Nobel Prize in?",new String[]{"১৯১৩","১৯০১","১৯২১","১৯৩০"},new String[]{"1913","1901","1921","1930"});
  q("সাহিত্য","Literature","‘পথের পাঁচালী’ উপন্যাসের লেখক কে?","Author of 'Pather Panchali'?",new String[]{"বিভূতিভূষণ বন্দ্যোপাধ্যায়","মানিক বন্দ্যোপাধ্যায়","তারাশঙ্কর বন্দ্যোপাধ্যায়","শরৎচন্দ্র চট্টোপাধ্যায়"},new String[]{"Bibhutibhushan Bandyopadhyay","Manik Bandyopadhyay","Tarashankar Bandyopadhyay","Sarat Chandra Chattopadhyay"});
  q("সাহিত্য","Literature","‘লালসালু’ উপন্যাসের লেখক কে?","Author of 'Lalsalu'?",new String[]{"সৈয়দ ওয়ালীউল্লাহ","হুমায়ূন আহমেদ","আখতারুজ্জামান ইলিয়াস","শওকত ওসমান"},new String[]{"Syed Waliullah","Humayun Ahmed","Akhtaruzzaman Elias","Shawkat Osman"});
  q("সাধারণ","General","এক বছরে মাস কয়টি?","Months in a year?",new String[]{"১২","১০","১১","১৩"},new String[]{"12","10","11","13"});
  q("সাধারণ","General","এক সপ্তাহে দিন কয়টি?","Days in a week?",new String[]{"৭","৫","৬","৮"},new String[]{"7","5","6","8"});
  q("সাধারণ","General","এক ঘণ্টায় মিনিট কয়টি?","Minutes in an hour?",new String[]{"৬০","৩০","৯০","১০০"},new String[]{"60","30","90","100"});
  q("সাধারণ","General","CPU-এর পূর্ণরূপ কোনটি?","Full form of CPU?",new String[]{"Central Processing Unit","Computer Personal Unit","Central Program Unit","Control Processing Unit"},new String[]{"Central Processing Unit","Computer Personal Unit","Central Program Unit","Control Processing Unit"});
  q("সাধারণ","General","WWW-এর উদ্ভাবক কে?","Inventor of WWW?",new String[]{"টিম বার্নার্স-লি","বিল গেটস","স্টিভ জবস","মার্ক জাকারবার্গ"},new String[]{"Tim Berners-Lee","Bill Gates","Steve Jobs","Mark Zuckerberg"});
  q("ইসলাম","Islam","পবিত্র কুরআনে সূরা কয়টি?","How many surahs in the Quran?",new String[]{"১১৪","৯৯","১০০","১২০"},new String[]{"114","99","100","120"});
  q("ইসলাম","Islam","রমজান হিজরি বছরের কত নম্বর মাস?","Ramadan is which Hijri month?",new String[]{"৯ম","৭ম","৮ম","১০ম"},new String[]{"9th","7th","8th","10th"});
  q("ইসলাম","Islam","হজ কোন হিজরি মাসে হয়?","Hajj is in which Hijri month?",new String[]{"জিলহজ","মহররম","রজব","শাওয়াল"},new String[]{"Dhul-Hijjah","Muharram","Rajab","Shawwal"});
  q("বাংলাদেশ","Bangladesh","জাতীয় সংসদ ভবনের স্থপতি কে?","Architect of Jatiya Sangsad Bhaban?",new String[]{"লুই কান","ফজলুর রহমান খান","মাজহারুল ইসলাম","চার্লস কোরিয়া"},new String[]{"Louis Kahn","Fazlur Rahman Khan","Muzharul Islam","Charles Correa"});
  q("বিশ্ব","World","WHO-এর সদর দপ্তর কোথায়?","Where is WHO headquarters?",new String[]{"জেনেভা","নিউইয়র্ক","প্যারিস","লন্ডন"},new String[]{"Geneva","New York","Paris","London"});
  q("বিজ্ঞান","Science","লাল রক্তকণিকা কী বহন করে?","Red blood cells carry what?",new String[]{"অক্সিজেন","খাবার","হরমোন","পানি"},new String[]{"Oxygen","Food","Hormones","Water"});
  q("খেলা","Sports","FIFA বিশ্বকাপ কত বছর পরপর হয়?","FIFA World Cup every how many years?",new String[]{"৪ বছর","২ বছর","৩ বছর","৬ বছর"},new String[]{"4 years","2 years","3 years","6 years"});
  q("বাংলাদেশ","Bangladesh","বাংলাদেশের জাতীয় পশু কোনটি?","National animal of Bangladesh?",new String[]{"বেঙ্গল টাইগার","হাতি","হরিণ","ভালুক"},new String[]{"Bengal tiger","Elephant","Deer","Bear"});
  q("সাধারণ","General","ত্রিভুজের কোণগুলোর যোগফল কত?","Sum of angles in a triangle?",new String[]{"১৮০°","৯০°","২৭০°","৩৬০°"},new String[]{"180°","90°","270°","360°"});
  q("সাধারণ","General","১ কিলোমিটারে মিটার কত?","Metres in 1 kilometre?",new String[]{"১০০০","১০০","৫০০","১০০০০"},new String[]{"1000","100","500","10000"});
 }
}
