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
        Matcher m = Pattern.compile("(상호|법인명\\(단체명\\))[: ]*(.+)").matcher(text);
        return m.find() ? m.group(2).trim() : null;
    }

    public static String parseAddress(String text) {
        Matcher m = Pattern.compile("(사업장소재지|주소)[: ]*(.+)").matcher(text);
        return m.find() ? m.group(2).trim() : null;
    }

    public static String parseBizType(String text) {
        Matcher m = Pattern.compile("(업태)[: ]*(.+)").matcher(text);
        return m.find() ? m.group(2).trim() : null;
    }

    public static String parseBizSubtype(String text) {
        Matcher m = Pattern.compile("(업종|종목)[: ]*(.+)").matcher(text);
        return m.find() ? m.group(2).trim() : null;
    }
}
