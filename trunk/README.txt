Jakarta Commons HTTP Client
===========================

Welcome to the httpclient component of the Jakarta Commons
project.

To compile the source, you'll want the excellent Ant utility.
It can be found here :

  http://jakarta.apache.org/ant/

You'll also need an implementation of the
Java Secure Socket Extension, a standard Java
extension available from :

  http://java.sun.com/products/jsse

To let the build and test process use JSSE, you may make a
copy of the build.properties.sample file, rename to
build.properties, and modify it to reflect the location of
the jsse.jar, jnet.jar and jcert.jar on your computer.

You'll also need to configure your JRE to use JSSE as a
security provider.  To do this, edit the java.security file
(typically in [JAVA-HOME]/jre/lib/security) and add the line:

security.provider.<n>=com.sun.net.ssl.internal.ssl.Provider

where <n> is one greater than the existing security.provider.*
properties.

NOTE: On Windows, the standard JDK install will create two
JRE installations, one in %JAVA_HOME% and the other in
your Program Files folder.  Typically the one in Program Files
is the one that matters.

(Note that JSSE is only needed at runtime if you are going
to be using HTTPS URLs.  You will need it to build from source,
however.)


For testing the project, you will also need JUnit :

  http://www.junit.org/

To let the test process find JUnit, you may make a
copy of the build.properties.sample file, rename to
build.properties,  and modify it to reflect
the location of the junit.jar on your computer.

(Note that JUnit is only needed to build and execute
the unit tests.  It is not needed to build the
"regular" classes, nor is it needed at runtime.)

Once you have Ant propertly installed, and the
build.properties file correctly reflects the location
of JUnit and JSSE, you are ready to build and test.

To compile and test the component :

$ ant test

To build a jar :

$ ant dist

To build the API documentation :

$ ant javadoc

To build the jar and API doc at once :

$ ant dist
