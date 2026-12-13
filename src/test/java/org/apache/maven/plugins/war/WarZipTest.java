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

import javax.inject.Provider;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.apache.maven.api.di.Provides;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoExtension;
import org.apache.maven.api.plugin.testing.MojoParameter;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugins.war.overlay.DefaultOverlay;
import org.apache.maven.plugins.war.stub.MavenZipProject;
import org.apache.maven.plugins.war.stub.MockSessionHelper;
import org.apache.maven.plugins.war.stub.WarArtifactStub;
import org.apache.maven.plugins.war.stub.ZipArtifactStub;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.UnArchiver;
import org.codehaus.plexus.archiver.dir.DirectoryArchiver;
import org.codehaus.plexus.archiver.jar.JarArchiver;
import org.codehaus.plexus.archiver.jar.JarUnArchiver;
import org.codehaus.plexus.archiver.manager.ArchiverManager;
import org.codehaus.plexus.archiver.manager.DefaultArchiverManager;
import org.codehaus.plexus.archiver.war.WarArchiver;
import org.codehaus.plexus.archiver.war.WarUnArchiver;
import org.codehaus.plexus.archiver.zip.ZipArchiver;
import org.codehaus.plexus.archiver.zip.ZipUnArchiver;
import org.junit.jupiter.api.Test;
import org.sonatype.plexus.build.incremental.BuildContext;
import org.sonatype.plexus.build.incremental.DefaultBuildContext;

import static org.apache.maven.api.plugin.testing.MojoExtension.getBasedir;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Olivier Lamy
 * @since 7 Oct 07
 */
@MojoTest
public class WarZipTest {

    @Provides
    @SuppressWarnings("unused")
    ArchiverManager archiverManager() {
        Map<String, Provider<Archiver>> archivers = new HashMap<>();
        archivers.put("war", WarArchiver::new);
        archivers.put("jar", JarArchiver::new);
        archivers.put("zip", ZipArchiver::new);
        archivers.put("dir", DirectoryArchiver::new);
        Map<String, Provider<UnArchiver>> unArchivers = new HashMap<>();
        unArchivers.put("war", WarUnArchiver::new);
        unArchivers.put("jar", JarUnArchiver::new);
        unArchivers.put("zip", ZipUnArchiver::new);
        return new DefaultArchiverManager(archivers, unArchivers, new HashMap<>());
    }

    @Provides
    @SuppressWarnings("unused")
    BuildContext buildContext() {
        return new DefaultBuildContext();
    }

    @InjectMojo(goal = "war", pom = "src/test/resources/unit/warziptest/war-with-zip.xml")
    @MojoParameter(name = "classesDirectory", value = "target/test-classes/unit/warziptest/one-zip-test-data/classes/")
    @MojoParameter(name = "warSourceDirectory", value = "target/test-classes/unit/warziptest/one-zip-test-data/source/")
    @MojoParameter(name = "webXml", value = "target/test-classes/unit/warziptest/one-zip-test-data/xml-config/web.xml")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warziptest/one-zip")
    @MojoParameter(name = "outputDirectory", value = "target/test-classes/unit/warziptest/one-zip-output")
    @MojoParameter(name = "warName", value = "simple")
    @MojoParameter(name = "workDirectory", value = "target/test-classes/unit/warziptest/work")
    @Test
    public void testOneZipWithNoSkip(WarMojo mojo) throws Exception {
        ZipArtifactStub zipArtifact = buildZipArtifact();
        Overlay overlay = new DefaultOverlay(zipArtifact);
        overlay.setType("zip");
        mojo.addOverlay(overlay);

        WarArtifactStub warArtifact = new WarArtifactStub(getBasedir());
        MavenZipProject project = new MavenZipProject();
        project.setArtifact(warArtifact);
        project.addArtifact(zipArtifact);
        mojo.setProject(project);
        MockSessionHelper.registerArtifacts(mojo.getSession(), Arrays.asList(zipArtifact));

        mojo.execute();

        Path webAppDirectory = mojo.getWebappDirectory().toPath();
        Path foo = webAppDirectory.resolve("foo.txt");
        assertTrue(Files.exists(foo), "foo.txt not exists");
        assertTrue(Files.isRegularFile(foo), "foo.txt not a file");

        Path barDirectory = webAppDirectory.resolve("bar");
        assertTrue(Files.exists(barDirectory), "bar directory not exists");
        assertTrue(Files.isDirectory(barDirectory), "bar not a directory");

        Path bar = barDirectory.resolve("bar.txt");
        assertTrue(Files.exists(bar), "bar/bar.txt not exists");
        assertTrue(Files.isRegularFile(bar), "bar/bar.txt not a file");
    }

    @InjectMojo(goal = "war", pom = "src/test/resources/unit/warziptest/war-with-zip.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-targetPath-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-targetPath-test-data/source/")
    @MojoParameter(
            name = "webXml",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-targetPath-test-data/xml-config/web.xml")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warziptest/one-zip-overlay-targetPath")
    @MojoParameter(
            name = "outputDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-targetPath-output")
    @MojoParameter(name = "warName", value = "simple")
    @MojoParameter(name = "workDirectory", value = "target/test-classes/unit/warziptest/work")
    @Test
    public void testOneZipWithTargetPathOverlay(WarMojo mojo) throws Exception {
        ZipArtifactStub zipArtifact = buildZipArtifact();
        Overlay overlay = new DefaultOverlay(zipArtifact);
        overlay.setSkip(false);
        overlay.setType("zip");
        overlay.setTargetPath("overridePath");
        mojo.addOverlay(overlay);

        WarArtifactStub warArtifact = new WarArtifactStub(getBasedir());
        MavenZipProject project = new MavenZipProject();
        project.setArtifact(warArtifact);
        project.addArtifact(zipArtifact);
        mojo.setProject(project);
        MockSessionHelper.registerArtifacts(mojo.getSession(), Arrays.asList(zipArtifact));

        mojo.execute();

        Path overridePath = mojo.getWebappDirectory().toPath().resolve("overridePath");
        Path foo = overridePath.resolve("foo.txt");
        assertTrue(Files.exists(foo), "foo.txt not exists");
        assertTrue(Files.isRegularFile(foo), "foo.txt not a file");

        Path barDirectory = overridePath.resolve("bar");
        assertTrue(Files.exists(barDirectory), "bar directory not exists");
        assertTrue(Files.isDirectory(barDirectory), "bar not a directory");

        Path bar = barDirectory.resolve("bar.txt");
        assertTrue(Files.exists(bar), "bar/bar.txt not exists");
        assertTrue(Files.isRegularFile(bar), "bar/bar.txt not a file");
    }

    @InjectMojo(goal = "war", pom = "src/test/resources/unit/warziptest/war-with-zip.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-skip-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-skip-test-data/source/")
    @MojoParameter(
            name = "webXml",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-skip-test-data/xml-config/web.xml")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warziptest/one-zip-overlay-skip")
    @MojoParameter(name = "outputDirectory", value = "target/test-classes/unit/warziptest/one-zip-overlay-skip-output")
    @MojoParameter(name = "warName", value = "simple")
    @MojoParameter(name = "workDirectory", value = "target/test-classes/unit/warziptest/work")
    @Test
    public void testOneZipDefaultSkip(WarMojo mojo) throws Exception {
        ZipArtifactStub zipArtifact = buildZipArtifact();
        WarArtifactStub warArtifact = new WarArtifactStub(getBasedir());
        MavenZipProject project = new MavenZipProject();
        project.setArtifact(warArtifact);
        project.addArtifact(zipArtifact);
        mojo.setProject(project);
        MockSessionHelper.registerArtifacts(mojo.getSession(), Arrays.asList(zipArtifact));

        mojo.execute();

        assertZipContentNotHere(mojo.getWebappDirectory());
    }

    @InjectMojo(goal = "war", pom = "src/test/resources/unit/warziptest/war-with-zip.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-skip-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-skip-test-data/source/")
    @MojoParameter(
            name = "webXml",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-skip-test-data/xml-config/web.xml")
    @MojoParameter(name = "webappDirectory", value = "target/test-classes/unit/warziptest/one-zip-overlay-skip")
    @MojoParameter(
            name = "outputDirectory",
            value = "target/test-classes/unit/warziptest/one-zip-overlay-force-skip-output")
    @MojoParameter(name = "warName", value = "simple")
    @MojoParameter(name = "workDirectory", value = "target/test-classes/unit/warziptest/work")
    @Test
    public void testOneZipWithForceSkip(WarMojo mojo) throws Exception {
        ZipArtifactStub zipArtifact = buildZipArtifact();
        WarArtifactStub warArtifact = new WarArtifactStub(getBasedir());
        MavenZipProject project = new MavenZipProject();
        project.setArtifact(warArtifact);
        project.addArtifact(zipArtifact);
        mojo.setProject(project);
        MockSessionHelper.registerArtifacts(mojo.getSession(), Arrays.asList(zipArtifact));

        Overlay overlay = new DefaultOverlay(zipArtifact);
        overlay.setSkip(true);
        overlay.setType("zip");
        mojo.addOverlay(overlay);

        mojo.execute();

        assertZipContentNotHere(mojo.getWebappDirectory());
    }

    private ZipArtifactStub buildZipArtifact() throws Exception {
        File zipFile =
                new File(new File(MojoExtension.getBasedir(), "target/test-classes/unit/warziptest"), "foobar.zip");
        return new ZipArtifactStub("src/test/resources/unit/warziptest", "zip", zipFile);
    }

    private void assertZipContentNotHere(File webAppDirectory) {
        Path overridePath = webAppDirectory.toPath().resolve("overridePath");
        Path foo = overridePath.resolve("foo.txt");
        assertFalse(Files.exists(foo), "foo.txt exists");
        assertFalse(Files.isRegularFile(foo), "foo.txt a file");

        Path barDirectory = overridePath.resolve("bar");
        assertFalse(Files.exists(barDirectory), "bar directory exists");
        assertFalse(Files.isDirectory(barDirectory), "bar is a directory");

        Path bar = barDirectory.resolve("bar.txt");
        assertFalse(Files.exists(bar), "bar/bar.txt exists");
        assertFalse(Files.isRegularFile(bar), "bar/bar.txt is a file");
    }
}
