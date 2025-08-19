package com.example.shinhan_hmh_server.Image.Service;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Component
public class BizParser {

    public static String parseBizNumber(String text) {
        Matcher m = Pattern.compile("(등록번호|사업자등록번호)[: ]*([0-9\\- ]{10,20})").matcher(text);
        if (m.find()) {
            return m.group(2).replaceAll("[^0-9]", "")
                    .replaceFirst("(\\d{3})(\\d{2})(\\d{5})", "$1-$2-$3");
        }
        return null;
    }

    public static String parseBizName(String text) {
        Matcher m = Pattern.compile("(상호|법인명\\s*\\(\\s*단체명\\s*\\))\\s*[:：]\\s*(.+)").matcher(text);
        return m.find() ? m.group(2).trim() : null;
    }

    public static String parseOwnerName(String text) {
        text = text.replaceAll("대\\s*표\\s*자", "대표자");
        Pattern p = Pattern.compile("(대표자|대표자명|성명)\\s*[:：]?\\s*([가-힣A-Za-z·\\s]{2,30})(?=\\s*(개업연월일|법인등록번호|주소|사업장소재지|$))");
        Matcher m = p.matcher(text);
        return m.find() ? m.group(2).trim() : null;
    }

    public static String parseAddress(String text) {
        Matcher m = Pattern.compile("(사업장\\s*소재지|사업장소재지|주소)\\s*[:：]\\s*([\\s\\S]*?)(본점소재지|사업의 종류|국세청)").matcher(text);
        if (m.find()) {
            return m.group(2).trim().replaceAll("[\\n\\r]+", " ").trim();
        }
        return null;
    }

    public static String parseBizType(String text) {
        Matcher m = Pattern.compile("(업태)[:\\s]*([가-힣\\w\\s]{2,30})").matcher(text);
        if (m.find()) {
            String raw = m.group(2)
                    .replaceAll("[\\n\\r]+", " ")
                    .replaceAll("\\s{2,}", " ")
                    .replaceAll("(SERV|발\\s*급\\s*사유|종목).*", "")  // ← 여기 핵심
                    .trim();
            return raw;
        }
        return m.find() ? m.group(2).trim() : null;
    }


    public static String parseBizSubtype(String text) {
        Pattern p = Pattern.compile("종목\\s*[:：]?\\s*([\\s\\S]*?)(사업자 단위|전자세금|국세청|\\d{4}년|$)", Pattern.MULTILINE);
        Matcher m = p.matcher(text);

        if (m.find()) {
            String subtypeText = m.group(1).trim();

            if (subtypeText.contains("업태")) {
                subtypeText = subtypeText.substring(subtypeText.indexOf("업태") + 2).trim();
            }

            return subtypeText.split("[\\n\\r]")[0].trim();
        }
        return null;

    }
}
