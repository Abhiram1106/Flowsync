package com.flowsync.project;
import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Predicate;
import org.springframework.stereotype.Service;
@Service
public class SlugService {
    public String base(String name) {
        String value=Normalizer.normalize(name,Normalizer.Form.NFKD).replaceAll("\\p{M}+","")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");
        return value.isEmpty()?"project":value.substring(0,Math.min(value.length(),80)).replaceAll("-$","");
    }
    public String available(String name, Predicate<String> exists) {
        String base=base(name);
        for(int suffix=1;suffix<=10000;suffix++) {
            String candidate=suffix==1?base:base+"-"+suffix;
            if(!exists.test(candidate)) return candidate;
        }
        throw new com.flowsync.common.FlowSyncException(com.flowsync.common.ErrorCode.RESOURCE_CONFLICT);
    }
}
