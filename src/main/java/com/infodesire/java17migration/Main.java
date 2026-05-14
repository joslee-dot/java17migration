package com.infodesire.java17migration;

import org.apache.commons.lang3.SystemUtils;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.parser.ParseException;
import org.apache.velocity.runtime.resource.loader.StringResourceLoader;
import org.apache.velocity.runtime.resource.util.StringResourceRepository;

import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Main {

    public static void main(String[] args) throws ParseException {

        System.out.println( "java 17 migration" );
        System.out.println( "java.runtime.version: " + System.getProperty( "java.runtime.version" ) );

        System.out.println( "Check reflection access to jdk classes:" );
        System.out.println( "This code will only run, when access to the classes is granted, for instance with these JDK-Options:" );
        System.out.println( "--add-opens java.base/java.util=ALL-UNNAMED" );

        checkReflectionAccess();

        System.out.println( "OK" );

        System.out.println( "Check commons-lang3 SystemUtils (replaces commons-lang):" );
        System.out.println( "Java version: " + SystemUtils.JAVA_VERSION );
        System.out.println( "Is Java 17+: " + SystemUtils.isJavaVersionAtLeast(
                org.apache.commons.lang3.JavaVersion.JAVA_17 ) );

        System.out.println( "Check deprecated API migration:" );
        System.out.println( "Integer.valueOf(42) = " + Integer.valueOf( 42 ) );

        Map<String, Object> variables = new HashMap<>();
        variables.put( "who", "World" );
        Main main = new Main();
        String merged = main.velocity( "Hello ${who}!", variables );
        System.out.println( "Merged using velocity:\n" + merged );

        variables.put( "ext-debug", "1" );
        String hyphenMerged = main.velocityWithHyphens( "$ext-debug", variables );
        System.out.println( "Merged with hyphenated identifier:\n" + hyphenMerged );

    }

    /**
     * Verify reflective access to JDK internal fields.
     * Requires --add-opens java.base/java.util=ALL-UNNAMED on Java 9+.
     */
    public static List<String> checkReflectionAccess() {
        Map<String, String> map = new TreeMap<>();
        Class<?> pojoClass = map.getClass();
        List<String> fieldNames = new ArrayList<>();
        for( Field field : pojoClass.getDeclaredFields() ) {
            field.setAccessible( true );
            fieldNames.add( field.getName() );
        }
        return fieldNames;
    }

    public String velocity( String templateCode, Map<String, Object> variables ) throws ParseException {
        return mergeTemplate( templateCode, variables, false );
    }

    /**
     * Merge a Velocity template with support for hyphenated identifiers.
     * Velocity 2.x rejects hyphens in variable names by default;
     * set parser.allow_hyphen_in_identifiers=true to restore legacy behavior.
     */
    public String velocityWithHyphens( String templateCode, Map<String, Object> variables ) throws ParseException {
        return mergeTemplate( templateCode, variables, true );
    }

    private String mergeTemplate( String templateCode, Map<String, Object> variables,
                                  boolean allowHyphens ) throws ParseException {

        VelocityEngine engine = new VelocityEngine();
        engine.setProperty( "resource.loaders", "string" );
        engine.addProperty( "resource.loader.string.class", StringResourceLoader.class.getName() );
        engine.addProperty( "resource.loader.string.repository.static", "false" );
        if( allowHyphens ) {
            engine.addProperty( "parser.allow_hyphen_in_identifiers", "true" );
        }
        engine.init();

        StringResourceRepository repo = (StringResourceRepository) engine.getApplicationAttribute(
                StringResourceLoader.REPOSITORY_NAME_DEFAULT );
        String templateName = "template_" + System.currentTimeMillis();
        repo.putStringResource( templateName, templateCode );

        VelocityContext context = new VelocityContext( variables );

        Template template = engine.getTemplate( templateName );
        StringWriter writer = new StringWriter();
        template.merge( context, writer );

        return writer.toString();

    }

}
