/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.plugins.war;

import javax.inject.Inject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.apache.commons.io.FileUtils;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoExtension;
import org.apache.maven.api.plugin.testing.MojoParameter;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.testing.stubs.ArtifactStub;
import org.apache.maven.plugins.war.stub.AarArtifactStub;
import org.apache.maven.plugins.war.stub.EJBArtifactStub;
import org.apache.maven.plugins.war.stub.EJBArtifactStubWithClassifier;
import org.apache.maven.plugins.war.stub.EJBClientArtifactStub;
import org.apache.maven.plugins.war.stub.IncludeExcludeWarArtifactStub;
import org.apache.maven.plugins.war.stub.JarArtifactStub;
import org.apache.maven.plugins.war.stub.MarArtifactStub;
import org.apache.maven.plugins.war.stub.MavenProjectArtifactsStub;
import org.apache.maven.plugins.war.stub.MavenProjectBasicStub;
import org.apache.maven.plugins.war.stub.PARArtifactStub;
import org.apache.maven.plugins.war.stub.ResourceStub;
import org.apache.maven.plugins.war.stub.TLDArtifactStub;
import org.apache.maven.plugins.war.stub.WarArtifactStub;
import org.apache.maven.plugins.war.stub.XarArtifactStub;
import org.junit.jupiter.api.Test;

import static org.apache.maven.api.plugin.testing.MojoExtension.getBasedir;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@MojoTest
public class WarExplodedMojoTest {

    @Inject
    private MavenSession mavenSession;

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar")
    @Test
    public void testSimpleExplodedWar(WarExplodedMojo mojo) throws Exception {
        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);
        ResourceStub[] resources = new ResourceStub[] {new ResourceStub()};
        resources[0].setDirectory(MojoExtension.getBasedir()
                + "/target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/resources/");
        mojo.setWebResources(resources);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        File expectedWebResourceFile = new File(webAppDirectory, "pix/panis_na.jpg");
        File expectedWEBINFDir = new File(webAppDirectory, "WEB-INF");
        File expectedMETAINFDir = new File(webAppDirectory, "META-INF");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedWebResourceFile.exists(), "resources doesn't exist: " + expectedWebResourceFile);
        assertTrue(expectedWEBINFDir.exists(), "WEB-INF not found");
        assertTrue(expectedMETAINFDir.exists(), "META-INF not found");

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedWebResourceFile.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar")
    @Test
    public void testSimpleExplodedWarWTargetPath(WarExplodedMojo mojo) throws Exception {
        ResourceStub[] resources = new ResourceStub[] {new ResourceStub()};
        resources[0].setDirectory(MojoExtension.getBasedir()
                + "/target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/resources/");
        resources[0].setTargetPath("targetPath");
        mojo.setWebResources(resources);

        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        File expectedWebResourceFile = new File(webAppDirectory, "targetPath/pix/panis_na.jpg");
        File expectedWEBINFDir = new File(webAppDirectory, "WEB-INF");
        File expectedMETAINFDir = new File(webAppDirectory, "META-INF");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedWebResourceFile.exists(), "resources doesn't exist: " + expectedWebResourceFile);
        assertTrue(expectedWEBINFDir.exists(), "WEB-INF not found");
        assertTrue(expectedMETAINFDir.exists(), "META-INF not found");

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedWebResourceFile.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithCustomWebXML-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithCustomWebXML-test-data/source/")
    @MojoParameter(
            name = "webXml",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithCustomWebXML-test-data/xml-config/web.xml")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithCustomWebXML")
    @Test
    public void testExplodedWarWithCustomWebXML(WarExplodedMojo mojo) throws Exception {

        // configure mojo
        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        File expectedWEBXMLFile = new File(webAppDirectory, "WEB-INF/web.xml");
        File expectedMETAINFDir = new File(webAppDirectory, "META-INF");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedWEBXMLFile.exists(), "WEB XML not found: " + expectedWEBXMLFile);
        assertTrue(expectedMETAINFDir.exists(), "META-INF not found");
        assertEquals(
                mojo.getWebXml().getName(),
                new String(Files.readAllBytes(expectedWEBXMLFile.toPath()), StandardCharsets.UTF_8),
                "WEB XML not correct");

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedWEBXMLFile.delete();
        expectedMETAINFDir.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithContainerConfigXML-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithContainerConfigXML-test-data/source/")
    @MojoParameter(
            name = "containerConfigXML",
            value =
                    "target/test-classes/unit/warexplodedmojo/ExplodedWarWithContainerConfigXML-test-data/xml-config/config.xml")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithContainerConfigXML")
    @Test
    public void testExplodedWarWithContainerConfigXML(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        File expectedContainerConfigXMLFile = new File(webAppDirectory, "META-INF/config.xml");
        File expectedWEBINFDir = new File(webAppDirectory, "WEB-INF");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedWEBINFDir.exists(), "WEB-INF not found");
        assertTrue(
                expectedContainerConfigXMLFile.exists(),
                "Container Config XML not found:" + expectedContainerConfigXMLFile);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedContainerConfigXMLFile.delete();
        expectedWEBINFDir.delete();
    }

    /**
     * @throws Exception in case of an error.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSimpleExternalWARFile-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSimpleExternalWARFile-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSimpleExternalWARFile")
    @MojoParameter(
            name = "workDirectory",
            value = "target/test-classes/unit/warexplodedmojo/test-dir/war/work-ExplodedWarWithSimpleExternalWARFile")
    @Test
    public void testExplodedWarWithSimpleExternalWARFile(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        WarArtifactStub warArtifact = new WarArtifactStub(getBasedir());
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        project.addArtifact(warArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation - META-INF is automatically excluded so remove the file from the list
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        File expectedWEBXMLFile = new File(webAppDirectory, "WEB-INF/web.xml");
        File expectedWARFile = new File(webAppDirectory, "/org/sample/company/test.jsp");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        // check simple.war in the unit test dir under resources to verify the list of files
        assertTrue(expectedWEBXMLFile.exists(), "web xml not found: " + expectedWEBXMLFile);
        assertTrue(expectedWARFile.exists(), "war file not found: " + expectedWARFile);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedWEBXMLFile.delete();
        expectedWARFile.delete();
    }

    /**
     * Merge a dependent WAR when a file in the war source directory overrides one found in the WAR.
     * @throws Exception in case of an error.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarMergeWarLocalFileOverride-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarMergeWarLocalFileOverride-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarMergeWarLocalFileOverride")
    @MojoParameter(
            name = "workDirectory",
            value = "target/test-classes/unit/warexplodedmojo/test-dir/war/work-ExplodedWarMergeWarLocalFileOverride")
    @Test
    public void testExplodedWarMergeWarLocalFileOverride(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        WarArtifactStub warArtifact = new WarArtifactStub(getBasedir());
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        project.addArtifact(warArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedFile = new File(webAppDirectory, "/org/sample/company/test.jsp");

        assertTrue(expectedFile.exists(), "file not found: " + expectedFile);
        assertEquals(
                "org/sample/company/test.jsp",
                new String(Files.readAllBytes(expectedFile.toPath()), StandardCharsets.UTF_8),
                "file incorrect");

        // check when the merged war file is newer - so set an old time on the local file
        File simpleJSP = new File(
                MojoExtension.getBasedir(),
                "target/test-classes/unit/warexplodedmojo/testExplodedWarMergeWarLocalFileOverride-test-data/source/org/sample/company/test.jsp");
        long time =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse("2005-1-1").getTime();
        simpleJSP.setLastModified(time);
        mojo.execute();

        expectedFile.setLastModified(time);
        assertTrue(expectedFile.exists(), "file not found: " + expectedFile);
        assertEquals(
                "org/sample/company/test.jsp",
                new String(Files.readAllBytes(expectedFile.toPath()), StandardCharsets.UTF_8),
                "file incorrect");

        // housekeeping
        expectedFile.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithEJB-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithEJB-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithEJB")
    @Test
    public void testExplodedWarWithEJB(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        EJBArtifactStub ejbArtifact = new EJBArtifactStub(getBasedir());
        project.addArtifact(ejbArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedEJBArtifact = new File(webAppDirectory, "WEB-INF/lib/ejbartifact-0.0-Test.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedEJBArtifact.exists(), "ejb artifact not found: " + expectedEJBArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedEJBArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithJar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithJar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithJar")
    @Test
    public void testExplodedWarWithJar(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        ArtifactStub jarArtifact = new JarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        project.addArtifact(jarArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedJarArtifact = new File(webAppDirectory, "WEB-INF/lib/jarartifact-0.0-Test.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedJarArtifact.exists(), "jar artifact not found: " + expectedJarArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedJarArtifact.delete();
    }

    /**
     * @throws Exception in case of an error.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithEJB-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithEJB-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithEJB")
    @Test
    public void testExplodedWarWithEJBClient(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        EJBClientArtifactStub ejbArtifact = new EJBClientArtifactStub(getBasedir());
        project.addArtifact(ejbArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedEJBArtifact = new File(webAppDirectory, "WEB-INF/lib/ejbclientartifact-0.0-Test-client.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedEJBArtifact.exists(), "ejb artifact not found: " + expectedEJBArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedEJBArtifact.delete();
    }

    /**
     * @throws Exception in case of an error.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithTLD-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithTLD-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithTLD")
    @Test
    public void testExplodedWarWithTLD(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        TLDArtifactStub tldArtifact = new TLDArtifactStub(getBasedir());
        project.addArtifact(tldArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedTLDArtifact = new File(webAppDirectory, "WEB-INF/tld/tldartifact-0.0-Test.tld");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedTLDArtifact.exists(), "tld artifact not found: " + expectedTLDArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedTLDArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithPAR-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithPAR-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithPAR")
    @Test
    public void testExplodedWarWithPAR(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        PARArtifactStub parartifact = new PARArtifactStub(getBasedir());
        project.addArtifact(parartifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedPARArtifact = new File(webAppDirectory, "WEB-INF/lib/parartifact-0.0-Test.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedPARArtifact.exists(), "par artifact not found: " + expectedPARArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedPARArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithAar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithAar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithAar")
    @Test
    public void testExplodedWarWithAar(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        ArtifactStub aarArtifact = new AarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        project.addArtifact(aarArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedJarArtifact = new File(webAppDirectory, "WEB-INF/services/aarartifact-0.0-Test.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedJarArtifact.exists(), "jar artifact not found: " + expectedJarArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedJarArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithMar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithMar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithMar")
    @Test
    public void testExplodedWarWithMar(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        ArtifactStub marArtifact = new MarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        project.addArtifact(marArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedJarArtifact = new File(webAppDirectory, "WEB-INF/modules/marartifact-0.0-Test.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedJarArtifact.exists(), "jar artifact not found: " + expectedJarArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedJarArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithXar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithXar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithXar")
    @Test
    public void testExplodedWarWithXar(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        ArtifactStub xarArtifact = new XarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        project.addArtifact(xarArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedJarArtifact = new File(webAppDirectory, "WEB-INF/extensions/xarartifact-0.0-Test.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedJarArtifact.exists(), "jar artifact not found: " + expectedJarArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedJarArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithDuplicateDependencies-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithDuplicateDependencies-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithDuplicateDependencies")
    @Test
    public void testExplodedWarWithDuplicateDependencies(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        EJBArtifactStub ejbArtifact = new EJBArtifactStub(getBasedir());
        ejbArtifact.setGroupId("org.sample.ejb");
        EJBArtifactStub ejbArtifactDup = new EJBArtifactStub(getBasedir());
        ejbArtifactDup.setGroupId("org.dup.ejb");
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        project.addArtifact(ejbArtifact);
        project.addArtifact(ejbArtifactDup);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedEJBArtifact = new File(webAppDirectory, "WEB-INF/lib/org.sample.ejb-ejbartifact-0.0-Test.jar");
        File expectedEJBDupArtifact = new File(webAppDirectory, "WEB-INF/lib/org.dup.ejb-ejbartifact-0.0-Test.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedEJBArtifact.exists(), "ejb artifact not found: " + expectedEJBArtifact);
        assertTrue(expectedEJBDupArtifact.exists(), "ejb dup artifact not found: " + expectedEJBDupArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedEJBArtifact.delete();
        expectedEJBDupArtifact.delete();
    }

    /**
     * @throws Exception in case of an error.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarDuplicateWithClassifier-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarDuplicateWithClassifier-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarDuplicateWithClassifier")
    @Test
    public void testExplodedWarDuplicateWithClassifier(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        EJBArtifactStub ejbArtifact = new EJBArtifactStub(getBasedir());
        ejbArtifact.setGroupId("org.sample.ejb");
        EJBArtifactStubWithClassifier ejbArtifactDup = new EJBArtifactStubWithClassifier(getBasedir());
        ejbArtifactDup.setGroupId("org.sample.ejb");
        ejbArtifactDup.setClassifier("classifier");
        project.addArtifact(ejbArtifact);
        project.addArtifact(ejbArtifactDup);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedEJBArtifact = new File(webAppDirectory, "WEB-INF/lib/ejbartifact-0.0-Test.jar");
        File expectedEJBDupArtifact = new File(webAppDirectory, "WEB-INF/lib/ejbartifact-0.0-Test-classifier.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedEJBArtifact.exists(), "ejb artifact not found: " + expectedEJBArtifact);
        assertTrue(expectedEJBDupArtifact.exists(), "ejb dup artifact not found: " + expectedEJBDupArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedEJBArtifact.delete();
        expectedEJBDupArtifact.delete();
    }

    /**
     * @throws Exception in case of an error.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithClasses-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithClasses-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithClasses")
    @Test
    public void testExplodedWarWithClasses(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedClass = new File(webAppDirectory, "WEB-INF/classes/sample-servlet.clazz");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedClass.exists(), "classes not found: " + expectedClass);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedClass.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSourceIncludeExclude-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSourceIncludeExclude-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSourceIncludeExclude")
    @MojoParameter(name = "warSourceIncludes", value = "**/*sit.jsp")
    @MojoParameter(name = "warSourceExcludes", value = "**/last*.*")
    @Test
    public void testExplodedWarWithSourceIncludeExclude(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        File expectedWEBXMLDir = new File(webAppDirectory, "WEB-INF");
        File expectedMETAINFDir = new File(webAppDirectory, "META-INF");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertFalse(expectedWebSource2File.exists(), "source files found: " + expectedWebSource2File);
        assertTrue(expectedWEBXMLDir.exists(), "WEB XML not found: " + expectedWEBXMLDir);
        assertTrue(expectedMETAINFDir.exists(), "META-INF not found");

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedWEBXMLDir.delete();
        expectedMETAINFDir.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value =
                    "target/test-classes/unit/warexplodedmojo/ExplodedWarWithWarDependencyIncludeExclude-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value =
                    "target/test-classes/unit/warexplodedmojo/ExplodedWarWithWarDependencyIncludeExclude-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithWarDependencyIncludeExclude")
    @MojoParameter(name = "dependentWarIncludes", value = "**/*Include.jsp,**/*.xml")
    @MojoParameter(name = "dependentWarExcludes", value = "**/*Exclude*,**/MANIFEST.MF")
    @MojoParameter(
            name = "workDirectory",
            value =
                    "target/test-classes/unit/warexplodedmojo/test-dir/war/work-ExplodedWarWithWarDependencyIncludeExclude")
    @Test
    public void testExplodedWarWithWarDependencyIncludeExclude(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        IncludeExcludeWarArtifactStub includeexcludeWarArtifact = new IncludeExcludeWarArtifactStub(getBasedir());
        project.addArtifact(includeexcludeWarArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        File expectedManifestFile = new File(webAppDirectory, "META-INF/MANIFEST.MF");
        File expectedWEBXMLFile = new File(webAppDirectory, "WEB-INF/web.xml");
        File expectedIncludedWARFile = new File(webAppDirectory, "/org/sample/company/testInclude.jsp");
        File expectedExcludedWarfile = new File(webAppDirectory, "/org/sample/companyExclude/test.jsp");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        // check include-exclude.war in the unit test dir under resources to verify the list of files
        assertTrue(expectedWEBXMLFile.exists(), "web xml not found: " + expectedWEBXMLFile);
        assertFalse(expectedManifestFile.exists(), "manifest file found: " + expectedManifestFile);
        assertTrue(expectedIncludedWARFile.exists(), "war file not found: " + expectedIncludedWARFile);
        assertFalse(expectedExcludedWarfile.exists(), "war file not found: " + expectedExcludedWarfile);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedManifestFile.delete();
        expectedWEBXMLFile.delete();
        expectedIncludedWARFile.delete();
        expectedExcludedWarfile.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value =
                    "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSourceModificationCheck-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSourceModificationCheck-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithSourceModificationCheck")
    @Test
    public void testExplodedWarWithSourceModificationCheck(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);

        // destination file is already created manually containing an "error" string
        // source is newer than the destination file
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWEBINFDir = new File(webAppDirectory, "WEB-INF");
        File expectedMETAINFDir = new File(webAppDirectory, "META-INF");
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedWEBINFDir.exists(), "WEB-INF not found");
        assertTrue(expectedMETAINFDir.exists(), "META-INF not found");

        // 1st phase destination is older than source
        // destination starts with a value of error replaced with a blank source
        assertNotEquals(
                "error",
                new String(Files.readAllBytes(expectedWebSourceFile.toPath()), StandardCharsets.UTF_8),
                "source files not updated with new copy: " + expectedWebSourceFile);

        // housekeeping
        expectedWEBINFDir.delete();
        expectedMETAINFDir.delete();
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithFileNameMapping-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithFileNameMapping-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithFileNameMapping")
    @MojoParameter(name = "outputFileNameMapping", value = "@{artifactId}@.@{extension}@")
    @Test
    public void testExplodedWarWithOutputFileNameMapping(WarExplodedMojo mojo) throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        ArtifactStub jarArtifact = new JarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        project.addArtifact(jarArtifact);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedJarArtifact = new File(webAppDirectory, "WEB-INF/lib/jarartifact.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedJarArtifact.exists(), "jar artifact not found: " + expectedJarArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedJarArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value =
                    "target/test-classes/unit/warexplodedmojo/ExplodedWarWithFileNameMappingAndDuplicateDependencies-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value =
                    "target/test-classes/unit/warexplodedmojo/ExplodedWarWithFileNameMappingAndDuplicateDependencies-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithFileNameMappingAndDuplicateDependencies")
    @MojoParameter(name = "outputFileNameMapping", value = "@{artifactId}@.@{extension}@")
    @Test
    public void testExplodedWarWithOutputFileNameMappingAndDuplicateDependencies(WarExplodedMojo mojo)
            throws Exception {
        // configure mojo
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        EJBArtifactStub ejbArtifact = new EJBArtifactStub(getBasedir());
        ejbArtifact.setGroupId("org.sample.ejb");
        EJBArtifactStub ejbArtifactDup = new EJBArtifactStub(getBasedir());
        ejbArtifactDup.setGroupId("org.dup.ejb");
        project.addArtifact(ejbArtifact);
        project.addArtifact(ejbArtifactDup);
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        File webAppDirectory = mojo.getWebappDirectory();
        File expectedWebSourceFile = new File(webAppDirectory, "pansit.jsp");
        File expectedWebSource2File = new File(webAppDirectory, "org/web/app/last-exile.jsp");
        // final name form is <artifactId>-<version>.<type>
        File expectedEJBArtifact = new File(webAppDirectory, "WEB-INF/lib/org.sample.ejb-ejbartifact.jar");
        File expectedEJBDupArtifact = new File(webAppDirectory, "WEB-INF/lib/org.dup.ejb-ejbartifact.jar");

        assertTrue(expectedWebSourceFile.exists(), "source files not found: " + expectedWebSourceFile);
        assertTrue(expectedWebSource2File.exists(), "source files not found: " + expectedWebSource2File);
        assertTrue(expectedEJBArtifact.exists(), "ejb artifact not found: " + expectedEJBArtifact);
        assertTrue(expectedEJBDupArtifact.exists(), "ejb dup artifact not found: " + expectedEJBDupArtifact);

        // housekeeping
        expectedWebSourceFile.delete();
        expectedWebSource2File.delete();
        expectedEJBArtifact.delete();
        expectedEJBDupArtifact.delete();
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithUserManifest")
    @Test
    public void testExplodedWarWithUserManifest(WarExplodedMojo mojo) throws Exception {
        mojo.getArchive()
                .setManifestFile(new File(
                        getBasedir(),
                        "target/test-classes/unit/warexplodedmojo/ExplodedWarWithUserManifest-test-data/MANIFEST.MF"));
        mojo.setProject(new MavenProjectBasicStub());
        mojo.execute();

        File manifest = new File(mojo.getWebappDirectory(), "META-INF/MANIFEST.MF");
        assertTrue(manifest.isFile(), "manifest not found: " + manifest);
        String content = new String(Files.readAllBytes(manifest.toPath()), StandardCharsets.UTF_8);
        assertTrue(content.contains("Manifest-Version: 1.0"), "Manifest-Version header not found");
        assertTrue(content.contains("Bundle-Name: Dummy Bundle"), "Bundle-Name header not found");
        assertTrue(content.contains("Bundle-SymbolicName: dummy.bundle"), "Bundle-SymbolicName header not found");
        assertTrue(content.contains("Bundle-Version: 1.0.0.SNAPSHOT"), "Bundle-Version header not found");
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarPackagingExcludesGlob")
    @MojoParameter(name = "packagingExcludes", value = "WEB-INF/lib/*io*.jar")
    @Test
    public void testExplodedWarPackagingExcludesGlob(WarExplodedMojo mojo) throws Exception {
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        project.addArtifact(createJarArtifact("commons-io"));
        project.addArtifact(createJarArtifact("commons-lang3"));
        mojo.setProject(project);
        mojo.execute();

        String[] libraries = new File(mojo.getWebappDirectory(), "WEB-INF/lib").list();
        assertArrayEquals(new String[] {"commons-lang3-0.0-Test.jar"}, libraries, "only one dependency is copied");
    }

    private JarArtifactStub createJarArtifact(String artifactId) {
        JarArtifactStub artifact = new JarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        artifact.setArtifactId(artifactId);
        return artifact;
    }

    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithWebResourceRoot-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithWebResourceRoot-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedmojo/ExplodedWarWithWebResourceRoot")
    @Test
    public void testExplodedWarWithWebResourceInRootTargetPath(WarExplodedMojo mojo) throws Exception {
        ResourceStub[] resources = new ResourceStub[] {new ResourceStub()};
        resources[0].setDirectory(MojoExtension.getBasedir()
                + "/target/test-classes/unit/warexplodedmojo/ExplodedWarWithWebResourceRoot-test-data/resources/");
        resources[0].setTargetPath("/");
        resources[0].setFiltering(false);
        mojo.setWebResources(resources);
        mojo.setProject(new MavenProjectBasicStub());
        mojo.execute();

        File webAppDirectory = mojo.getWebappDirectory();
        assertTrue(new File(webAppDirectory, "WEB-INF/web.xml").isFile(), "web.xml not found");
        assertTrue(new File(webAppDirectory, "index.jsp").isFile(), "index.jsp not found");
        assertTrue(new File(webAppDirectory, "another.jsp").isFile(), "another.jsp not found in the root");
    }

    /**
     * Test for MWAR-443: Files placed by maven-dependency-plugin in WEB-INF/lib
     * for provided-scope artifacts should not be deleted by the WAR plugin,
     * while stale files not part of the current project are still removed.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/MWAR443Test")
    @MojoParameter(name = "outdatedCheckPath", value = "WEB-INF/lib/")
    @Test
    public void testProvidedScopeArtifactPlacedByDependencyPluginShouldNotBeDeleted(WarExplodedMojo mojo)
            throws Exception {
        // Ensure session has a start time so the outdated resource detection is active.
        // Uses same pattern as WarExplodedMojoFilteringTest which also calls
        // when(mavenSession.get...()).thenReturn(...)
        when(mavenSession.getStartTime()).thenReturn(new Date());

        // A provided-scope library artifact is not copied by the WAR plugin itself, but may
        // have been placed in WEB-INF/lib by another plugin (e.g., maven-dependency-plugin).
        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        JarArtifactStub providedArtifact = new JarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        providedArtifact.setScope(Artifact.SCOPE_PROVIDED);
        providedArtifact.setArtifactId("derbyLocale_cs");
        providedArtifact.setVersion("10.14.2.0");
        project.addArtifact(providedArtifact);
        mojo.setProject(project);

        File webAppDirectory = mojo.getWebappDirectory();
        File libDir = new File(webAppDirectory, "WEB-INF/lib");
        // file placed by maven-dependency-plugin for the provided-scope artifact, older than the session
        File providedJar = new File(libDir, "derbyLocale_cs-10.14.2.0.jar");
        // stale file from a previous build that is not part of the current project
        File staleRuntimeJar = new File(libDir, "stale-runtime-1.0.jar");
        try {
            libDir.mkdirs();
            providedJar.createNewFile();
            staleRuntimeJar.createNewFile();
            // Set timestamps to the past (before session start)
            providedJar.setLastModified(0L);
            staleRuntimeJar.setLastModified(0L);

            mojo.execute();

            // The file placed by another plugin should NOT be deleted
            assertTrue(providedJar.exists(), "provided-scope artifact should not be deleted by WAR plugin");
            // Stale files that are not part of the current project are still removed
            assertFalse(staleRuntimeJar.exists(), "stale runtime artifact should be deleted by WAR plugin");
        } finally {
            FileUtils.deleteDirectory(webAppDirectory);
        }
    }

    /**
     * Test for MWAR-443: With an {@code outputFileNameMapping} configured, files placed by
     * maven-dependency-plugin for provided-scope artifacts should not be deleted by the WAR plugin.
     */
    @InjectMojo(goal = "exploded", pom = "src/test/resources/unit/warexplodedmojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedmojo/SimpleExplodedWar-test-data/source/")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warexplodedmojo/MWAR443TestStripVersion")
    @MojoParameter(name = "outdatedCheckPath", value = "WEB-INF/lib/")
    @MojoParameter(name = "outputFileNameMapping", value = "@{artifactId}@.@{extension}@")
    @Test
    public void testProvidedScopeArtifactPlacedByDependencyPluginWithFileNameMappingShouldNotBeDeleted(
            WarExplodedMojo mojo) throws Exception {
        when(mavenSession.getStartTime()).thenReturn(new Date());

        MavenProjectArtifactsStub project = new MavenProjectArtifactsStub();
        JarArtifactStub providedArtifact = new JarArtifactStub(getBasedir(), new DefaultArtifactHandler("jar"));
        providedArtifact.setScope(Artifact.SCOPE_PROVIDED);
        providedArtifact.setArtifactId("derbyLocale_cs");
        providedArtifact.setVersion("10.14.2.0");
        project.addArtifact(providedArtifact);
        mojo.setProject(project);

        File webAppDirectory = mojo.getWebappDirectory();
        File libDir = new File(webAppDirectory, "WEB-INF/lib");
        // with stripVersion-style mapping the dependency-plugin places the file without the version
        File providedJar = new File(libDir, "derbyLocale_cs.jar");
        try {
            libDir.mkdirs();
            providedJar.createNewFile();
            // Set timestamp to the past (before session start)
            providedJar.setLastModified(0L);

            mojo.execute();

            // The file placed by another plugin should NOT be deleted
            assertTrue(providedJar.exists(), "provided-scope artifact should not be deleted by WAR plugin");
        } finally {
            FileUtils.deleteDirectory(webAppDirectory);
        }
    }
}
