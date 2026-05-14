package com.infodesire.java17migration;

import org.apache.commons.lang3.JavaVersion;
import org.apache.commons.lang3.SystemUtils;
import org.apache.velocity.runtime.parser.ParseException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MainTest {

  // --- Velocity 2.x migration tests ---

  @Test
  public void velocityAndSpecialCharacters() throws ParseException {

    Main main = new Main();
    Map<String, Object> context = new HashMap<>();

    context.put( "who", "World" );
    assertEquals( "Hello World!", main.velocity( "Hello $who!", context ) );

    assertNotEquals( "Hello World", main.velocity( "Hello $who!", context ) );

    assertEquals( "Zurück", main.velocity( "Zurück", context ) );

  }

  @Test
  public void velocityWithHyphenatedIdentifiers() throws ParseException {

    Main main = new Main();
    Map<String, Object> context = new HashMap<>();

    context.put( "ext-debug", "1" );
    context.put( "my-var", "hello" );

    assertEquals( "1", main.velocityWithHyphens( "$ext-debug", context ) );
    assertEquals( "hello", main.velocityWithHyphens( "$my-var", context ) );
    assertEquals( "val=1", main.velocityWithHyphens( "val=$ext-debug", context ) );

  }

  @Test
  public void velocityEncodingSpecialCharacters() throws ParseException {

    Main main = new Main();
    Map<String, Object> context = new HashMap<>();

    assertEquals( "Ä Ö Ü ä ö ü ß", main.velocity( "Ä Ö Ü ä ö ü ß", context ) );
    assertEquals( "€ £ ¥", main.velocity( "€ £ ¥", context ) );
    assertEquals( "àáâãèéêìíîòóôõùúûñç", main.velocity( "àáâãèéêìíîòóôõùúûñç", context ) );

    context.put( "name", "Müller" );
    assertEquals( "Herr Müller", main.velocity( "Herr $name", context ) );

  }

  @Test
  public void velocityV2PropertyNames() throws ParseException {

    Main main = new Main();
    Map<String, Object> context = new HashMap<>();
    context.put( "x", "42" );
    assertEquals( "42", main.velocity( "$x", context ) );

  }

  // --- JPMS / reflection access tests ---

  @Test
  public void reflectionAccessToJdkInternalFields() {

    List<String> fieldNames = Main.checkReflectionAccess();
    assertNotNull( fieldNames );
    assertFalse( "TreeMap should have declared fields", fieldNames.isEmpty() );
    assertTrue( "TreeMap should have a comparator field",
            fieldNames.contains( "comparator" ) );

  }

  @Test
  public void reflectionSetAccessibleOnTreeMapFields() throws Exception {

    TreeMap<String, String> map = new TreeMap<>();
    Class<?> clazz = map.getClass();
    Field comparatorField = clazz.getDeclaredField( "comparator" );
    comparatorField.setAccessible( true );
    Object value = comparatorField.get( map );
    // TreeMap with no explicit comparator has null comparator field
    assertEquals( null, value );

  }

  // --- commons-lang3 migration tests (replaces commons-lang) ---

  @Test
  public void commonsLang3SystemUtils() {

    assertNotNull( "Java version should not be null", SystemUtils.JAVA_VERSION );
    assertTrue( "Should be running Java 17+",
            SystemUtils.isJavaVersionAtLeast( JavaVersion.JAVA_17 ) );

  }

  // --- Deprecated API migration tests ---

  @Test
  public void deprecatedApiIntegerValueOf() {

    // Java 17: new Integer(int) is deprecated for removal, use Integer.valueOf
    Integer val = Integer.valueOf( 42 );
    assertEquals( Integer.valueOf( 42 ), val );

    Integer parsed = Integer.valueOf( "123" );
    assertEquals( 123, parsed.intValue() );

  }

  @Test
  public void deprecatedApiBooleanValueOf() {

    // Java 17: new Boolean(boolean) is deprecated for removal
    Boolean t = Boolean.valueOf( true );
    assertTrue( t );

    Boolean f = Boolean.valueOf( "false" );
    assertFalse( f );

  }

  @Test
  public void deprecatedApiLongValueOf() {

    // Java 17: new Long(long) is deprecated for removal
    Long val = Long.valueOf( 100L );
    assertEquals( Long.valueOf( 100L ), val );

  }

}

