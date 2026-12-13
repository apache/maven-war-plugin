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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.apache.maven.api.di.Provides;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoParameter;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugins.war.stub.MavenProjectBasicStub;
import org.apache.maven.plugins.war.stub.ResourceStub;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

@MojoTest
public class WarInPlaceMojoTest {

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

    @InjectMojo(goal = "inplace", pom = "src/test/resources/unit/warexplodedinplacemojo/plugin-config.xml")
    @MojoParameter(
            name = "classesDirectory",
            value = "target/test-classes/unit/warexplodedinplacemojo/SimpleExplodedInplaceWar-test-data/classes/")
    @MojoParameter(
            name = "warSourceDirectory",
            value = "target/test-classes/unit/warexplodedinplacemojo/SimpleExplodedInplaceWar-test-data/source/")
    @MojoParameter(
            name = "webappDirectory",
            value = "target/test-classes/unit/warexplodedinplacemojo/SimpleExplodedInplaceWar")
    @Test
    public void testSimpleExplodedInplaceWar(WarInPlaceMojo mojo) throws Exception {
        // configure mojo
        ResourceStub[] resources = new ResourceStub[] {new ResourceStub()};
        resources[0].setDirectory(getBasedir()
                + "/target/test-classes/unit/warexplodedinplacemojo/SimpleExplodedInplaceWar-test-data/resources");
        mojo.setWebResources(resources);
        MavenProjectBasicStub project = new MavenProjectBasicStub();
        mojo.setProject(project);
        mojo.execute();

        // validate operation
        Path webAppSource = mojo.getWarSourceDirectory().toPath();
        Path expectedWebSourceFile = webAppSource.resolve("pansit.jsp");
        Path expectedWebSource2File = webAppSource.resolve("org/web/app/last-exile.jsp");
        Path expectedWebResourceFile = webAppSource.resolve("pix/panis_na.jpg");
        Path expectedWEBINFDir = webAppSource.resolve("WEB-INF");
        Path expectedMETAINFDir = webAppSource.resolve("META-INF");

        assertTrue(Files.exists(expectedWebSourceFile), "source files not found: " + expectedWebSourceFile);
        assertTrue(Files.exists(expectedWebSource2File), "source files not found: " + expectedWebSource2File);
        assertTrue(Files.exists(expectedWebResourceFile), "resources doesn't exist: " + expectedWebResourceFile);
        assertTrue(Files.exists(expectedWEBINFDir), "WEB-INF not found");
        assertTrue(Files.exists(expectedMETAINFDir), "META-INF not found");
    }
}
