package com.mashrafe.mygamingapp;
import java.util.*;
/** Gold Member extra quiz questions/categories. */
public class GoldQuizData{
 public static final List<QuizData.Q> ALL=new ArrayList<>();
 private static void q(String a,String b,String c,String d,String[] e,String[] f){ALL.add(new QuizData.Q(a,b,c,d,e,f));}
 static{
  q("প্রযুক্তি ⭐","Technology ⭐","Android কোন কোম্পানির তৈরি অপারেটিং সিস্টেম?","Android OS is developed by?",new String[]{"Google","Apple","Microsoft","Samsung"},new String[]{"Google","Apple","Microsoft","Samsung"});
  q("প্রযুক্তি ⭐","Technology ⭐","ইন্টারনেটে ওয়েবসাইটের ঠিকানাকে কী বলে?","A website address is called?",new String[]{"URL","CPU","RAM","USB"},new String[]{"URL","CPU","RAM","USB"});
  q("প্রযুক্তি ⭐","Technology ⭐","কম্পিউটারের অস্থায়ী মেমোরি কোনটি?","Temporary memory of a computer?",new String[]{"RAM","ROM","Hard Disk","DVD"},new String[]{"RAM","ROM","Hard Disk","DVD"});
  q("প্রযুক্তি ⭐","Technology ⭐","প্রথম প্রোগ্রামার হিসেবে কাকে ধরা হয়?","Considered the first programmer?",new String[]{"Ada Lovelace","Alan Turing","Bill Gates","Charles Babbage"},new String[]{"Ada Lovelace","Alan Turing","Bill Gates","Charles Babbage"});
  q("প্রযুক্তি ⭐","Technology ⭐","এক বাইটে বিট কয়টি?","Bits in one byte?",new String[]{"৮","৪","১৬","৩২"},new String[]{"8","4","16","32"});
  q("প্রযুক্তি ⭐","Technology ⭐","Wi-Fi দিয়ে কী হয়?","Wi-Fi is used for?",new String[]{"তারহীন ইন্টারনেট","চার্জ","ছাপানো","ঠান্ডা করা"},new String[]{"Wireless internet","Charging","Printing","Cooling"});
  q("কঠিন বিজ্ঞান ⭐","Hard Science ⭐","মানবদেহের সবচেয়ে বড় অঙ্গ কোনটি?","Largest organ of human body?",new String[]{"ত্বক","যকৃৎ","হৃৎপিণ্ড","মস্তিষ্ক"},new String[]{"Skin","Liver","Heart","Brain"});
  q("কঠিন বিজ্ঞান ⭐","Hard Science ⭐","সোনার রাসায়নিক প্রতীক কোনটি?","Chemical symbol of gold?",new String[]{"Au","Ag","Gd","Go"},new String[]{"Au","Ag","Gd","Go"});
  q("কঠিন বিজ্ঞান ⭐","Hard Science ⭐","পৃথিবীর কেন্দ্রে প্রধানত কোন ধাতু আছে?","Earth's core is mainly?",new String[]{"লোহা ও নিকেল","সোনা","তামা","অ্যালুমিনিয়াম"},new String[]{"Iron & nickel","Gold","Copper","Aluminium"});
  q("কঠিন বিজ্ঞান ⭐","Hard Science ⭐","DNA-এর আকৃতি কেমন?","Shape of DNA?",new String[]{"ডাবল হেলিক্স","বৃত্ত","ত্রিভুজ","সোজা রেখা"},new String[]{"Double helix","Circle","Triangle","Straight line"});
  q("কঠিন বিজ্ঞান ⭐","Hard Science ⭐","শব্দের গতি বাতাসে প্রায় কত?","Speed of sound in air about?",new String[]{"৩৪৩ মিটার/সেকেন্ড","১০০ মিটার/সেকেন্ড","১০০০ মিটার/সেকেন্ড","৩ লক্ষ কিমি/সেকেন্ড"},new String[]{"343 m/s","100 m/s","1000 m/s","300,000 km/s"});
  q("কঠিন বিজ্ঞান ⭐","Hard Science ⭐","সবচেয়ে হালকা গ্যাস কোনটি?","Lightest gas?",new String[]{"হাইড্রোজেন","হিলিয়াম","অক্সিজেন","নাইট্রোজেন"},new String[]{"Hydrogen","Helium","Oxygen","Nitrogen"});
  q("বিশ্ব ভূগোল ⭐","World Geography ⭐","আইসল্যান্ডের রাজধানী কোনটি?","Capital of Iceland?",new String[]{"রেইকিয়াভিক","অসলো","হেলসিঙ্কি","টালিন"},new String[]{"Reykjavik","Oslo","Helsinki","Tallinn"});
  q("বিশ্ব ভূগোল ⭐","World Geography ⭐","বৈকাল হ্রদ কোন দেশে?","Lake Baikal is in?",new String[]{"রাশিয়া","চীন","কানাডা","মঙ্গোলিয়া"},new String[]{"Russia","China","Canada","Mongolia"});
  q("বিশ্ব ভূগোল ⭐","World Geography ⭐","আন্দিজ পর্বতমালা কোন মহাদেশে?","Andes mountains are in?",new String[]{"দক্ষিণ আমেরিকা","উত্তর আমেরিকা","আফ্রিকা","এশিয়া"},new String[]{"South America","North America","Africa","Asia"});
  q("বিশ্ব ভূগোল ⭐","World Geography ⭐","মাদাগাস্কার কোন মহাসাগরে?","Madagascar is in which ocean?",new String[]{"ভারত মহাসাগর","প্রশান্ত","আটলান্টিক","আর্কটিক"},new String[]{"Indian Ocean","Pacific","Atlantic","Arctic"});
  q("বিশ্ব ভূগোল ⭐","World Geography ⭐","পানামা খাল কোন দুই মহাসাগর যুক্ত করে?","Panama Canal connects?",new String[]{"আটলান্টিক ও প্রশান্ত","ভারত ও প্রশান্ত","আটলান্টিক ও ভারত","আর্কটিক ও প্রশান্ত"},new String[]{"Atlantic & Pacific","Indian & Pacific","Atlantic & Indian","Arctic & Pacific"});
  q("বিশ্ব ভূগোল ⭐","World Geography ⭐","সবচেয়ে বেশি জনসংখ্যার দেশ (২০২৩ থেকে) কোনটি?","Most populous country since 2023?",new String[]{"ভারত","চীন","যুক্তরাষ্ট্র","ইন্দোনেশিয়া"},new String[]{"India","China","USA","Indonesia"});
  q("সাহিত্য ⭐","Literature ⭐","‘হাজার বছর ধরে’ উপন্যাসের লেখক কে?","Author of 'Hajar Bochor Dhore'?",new String[]{"জহির রায়হান","হুমায়ূন আহমেদ","আলাউদ্দিন আল আজাদ","শহীদুল্লা কায়সার"},new String[]{"Zahir Raihan","Humayun Ahmed","Alauddin Al Azad","Shahidullah Kaiser"});
  q("সাহিত্য ⭐","Literature ⭐","‘অগ্নিবীণা’ কাব্যগ্রন্থের কবি কে?","Poet of 'Agnibeena'?",new String[]{"কাজী নজরুল ইসলাম","রবীন্দ্রনাথ ঠাকুর","জীবনানন্দ দাশ","সুকান্ত ভট্টাচার্য"},new String[]{"Kazi Nazrul Islam","Rabindranath Tagore","Jibanananda Das","Sukanta Bhattacharya"});
  q("সাহিত্য ⭐","Literature ⭐","‘রূপসী বাংলা’ কাব্যের কবি কে?","Poet of 'Ruposhi Bangla'?",new String[]{"জীবনানন্দ দাশ","কাজী নজরুল ইসলাম","জসীমউদ্দীন","আহসান হাবীব"},new String[]{"Jibanananda Das","Kazi Nazrul Islam","Jasimuddin","Ahsan Habib"});
  q("সাহিত্য ⭐","Literature ⭐","শেক্সপিয়রের বিখ্যাত নাটক কোনটি?","Famous play by Shakespeare?",new String[]{"হ্যামলেট","ইলিয়াড","ওডিসি","ডন কিহোতে"},new String[]{"Hamlet","Iliad","Odyssey","Don Quixote"});
  q("কঠিন সাধারণ ⭐","Hard General ⭐","রোমান সংখ্যায় ৫০ কীভাবে লেখে?","50 in Roman numerals?",new String[]{"L","X","C","V"},new String[]{"L","X","C","V"});
  q("কঠিন সাধারণ ⭐","Hard General ⭐","এক ডজন মানে কয়টি?","One dozen means?",new String[]{"১২টি","১০টি","২০টি","১০০টি"},new String[]{"12","10","20","100"});
 }
}
