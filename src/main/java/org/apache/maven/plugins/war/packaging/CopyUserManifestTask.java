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
package org.apache.maven.plugins.war.packaging;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import org.apache.maven.api.plugin.MojoException;

/**
 * @author Haikal Saadh
 */
public class CopyUserManifestTask extends AbstractWarPackagingTask {

    public void performPackaging(WarPackagingContext context) throws MojoException {
        Path manifestPath = context.getArchive().getManifestFile();
        File userManifest = manifestPath != null ? manifestPath.toFile() : null;
        if (userManifest != null) {

            try {
                context.getLog().info("Copying manifest...");
                File metainfDir = new File(context.getWebappDirectory(), META_INF_PATH);
                copyFile(context, userManifest, new File(metainfDir, "MANIFEST.MF"), "META-INF/MANIFEST.MF", true);

            } catch (IOException e) {
                throw new MojoException("Error copying user manifest", e);
            }
        }
    }
}
