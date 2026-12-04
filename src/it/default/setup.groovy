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

// The war plugin resolves its artifacts from the session repositories only, which do not include
// repositories declared in settings.xml. Seed the stand-in artifacts into the local repository
// (no _remote.repositories tracking file, so they count as locally installed).
def mockRepo = new File( basedir, "../../../src/it/repo" ).canonicalFile
assert mockRepo.isDirectory()
mockRepo.eachFileRecurse( groovy.io.FileType.FILES ) { file ->
    File target = new File( localRepositoryPath, mockRepo.toPath().relativize( file.toPath() ).toString() )
    target.parentFile.mkdirs()
    target.bytes = file.bytes
}
return true
