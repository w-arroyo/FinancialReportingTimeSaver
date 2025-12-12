package org.example;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.Map;

public class TemplateService {

    private final TemplateEngine templateEngine;

    public TemplateService() {
        this.templateEngine = new TemplateEngine();
        ClassLoaderTemplateResolver classLoaderTemplateResolver=new ClassLoaderTemplateResolver();
        //classLoaderTemplateResolver.setPrefix("email/");
        //classLoaderTemplateResolver.setSuffix(".html");
        classLoaderTemplateResolver.setTemplateMode("HTML");
        classLoaderTemplateResolver.setCharacterEncoding("UTF-8");
        classLoaderTemplateResolver.setCacheable(true);
        templateEngine.setTemplateResolver(classLoaderTemplateResolver);
    }

    public String create(Map<String,Object> customVariables){
        Context context=new Context();
        customVariables.entrySet().forEach(
                variable-> context.setVariable(variable.getKey(),variable.getValue())
        );
        return templateEngine.process("email-template.html",context);
    }

}
