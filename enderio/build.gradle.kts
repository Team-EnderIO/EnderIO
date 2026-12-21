import java.text.SimpleDateFormat
import java.util.*

plugins {
    id("mod-common-conventions")
}

println("Building Ender IO version ${project.version}")

tasks.withType(JavaCompile::class) {
    options.compilerArgs.addAll(arrayOf("-Xmaxerrs", "1000"))
}
sourceSets {
    main {
        resources {
            srcDir("src/generated/resources")
        }
    }

    create("datagen") {
        compileClasspath += sourceSets.main.get().output
    }

    create("gametest") {
        compileClasspath += sourceSets.main.get().output
        //runtimeClasspath += configurations.getByName("gametestLocalRuntime")
    }
}

configurations {
    val localRuntime = create("localRuntime")

    runtimeClasspath {
        extendsFrom(localRuntime)
    }

    testImplementation {
        extendsFrom(implementation.get())
    }

    testCompileOnly {
        extendsFrom(compileOnly.get())
    }

    testRuntimeOnly {
        // TODO: Mekanism breaks our unit tests...
        exclude(group = "mekanism", module = "Mekanism")
        extendsFrom(runtimeOnly.get())
    }

    testAnnotationProcessor {
        extendsFrom(annotationProcessor.get())
    }

    named("datagenImplementation") {
        extendsFrom(implementation.get())
    }
    named("datagenCompileOnly") {
        extendsFrom(compileOnly.get())
    }
    named("datagenRuntimeOnly") {
        extendsFrom(runtimeOnly.get())
    }
    named("datagenAnnotationProcessor") {
        extendsFrom(annotationProcessor.get())
    }
    named("gametestImplementation") {
        extendsFrom(implementation.get())
    }
    named("gametestCompileOnly") {
        extendsFrom(compileOnly.get())
    }
    named("gametestRuntimeOnly") {
        extendsFrom(runtimeOnly.get())
    }
    named("gametestAnnotationProcessor") {
        extendsFrom(annotationProcessor.get())
    }
}

val neoforgeVersionRange: String by project

// https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    val localRuntime = configurations.named("localRuntime")

    // EnderIO bundles EnderCore.
    api(project(":endercore"))
    jarJar(project(":endercore"))

    // Include built-in "addons"
    jarJar(project(":enderio-modded-conduits"))
    localRuntime(project(":enderio-modded-conduits"))

    // Almost Unified
//    compileOnly(variantOf(libs.almostUnified) {
//        classifier("api")
//    })

    // JEI
    compileOnly(libs.bundles.jeiApi)
    localRuntime(libs.bundles.jei)

    // CC: Tweaked
//    compileOnly(libs.bundles.ccTweakedApi)
//    localRuntime(libs.ccTweakedForge)

    // Jade for conduit addon
    compileOnly(libs.jade)
    //localRuntime(libs.jade)

    //Athena ctm
    localRuntime(libs.athena)

    // Energy Meter
    //localRuntime(libs.energyMeter)

    // AE2
//    compileOnly(variantOf(libs.ae2) {
//        classifier("api")
//    })
//
//    localRuntime(libs.ae2)

    // TODO: Re-add Enchantment descriptions if we add enchantments again

    // Mekanism
//    compileOnly(variantOf(libs.mekanism) {
//        classifier("api")
//    })

//    localRuntime(libs.mekanism)

    //Laserio
//    compileOnly(libs.laserio)
//    localRuntime(libs.laserio)

    // Graphlib
    api(libs.graphlib)
    jarJar(libs.graphlib)

    // FTB Ultimine Addon
    // TODO: Stop including FTB Library when it is transitively available via Ultimine
    compileOnly(libs.ftbUltimine)
    compileOnly(libs.ftbLibrary)

    // TODO: Disabled until they fix Neo .21 compat
//    localRuntime(libs.ftbUltimine)
//    localRuntime(libs.ftbLibrary)

    // Curio compat
    compileOnly(libs.curios)
    localRuntime(libs.curios)

    // Sodium + Iris to test shader compatibility
    compileOnly(libs.iris)
//    localRuntime(libs.sodium)
//    localRuntime(libs.iris)

    // Unit tests
    testImplementation(libs.junitJupiter)
    testRuntimeOnly(libs.junitPlatformLauncher)
    testImplementation("net.neoforged:testframework:${neoforgeVersionRange}")

    // Mocks
    testImplementation(libs.mockito)
    testImplementation(libs.mockitoJunit)
    mockitoAgent(libs.mockito) { isTransitive = false }

    // Setup gametests
    val gametestImplementation by configurations.getting
    gametestImplementation("net.neoforged:testframework:${neoforgeVersionRange}") {
        isTransitive = false
    }

    // Also allow running gametests in client+server but don't declare as a dependency
    localRuntime("net.neoforged:testframework:${neoforgeVersionRange}") {
        isTransitive = false
    }
}

val neoforgeVersion: String by project
neoForge {
    enable {
        version = neoforgeVersion
        isDisableRecompilation = System.getenv("CI") == "true"
    }

    accessTransformers {
        publish(project.file("src/main/resources/META-INF/accesstransformer.cfg"))
    }

    addModdingDependenciesTo(sourceSets.getByName("datagen"))
    addModdingDependenciesTo(sourceSets.getByName("gametest"))

    val modEnderio = mods.create("modEnderio"){
        sourceSet(sourceSets.getByName("datagen"))
        sourceSet(sourceSets.getByName("main"))
    }

    val modEnderioGametests =  mods.create("modEnderioGametests") {
        sourceSet(sourceSets.getByName("gametest"))
    }

    runs {
        configureEach {
            logLevel = org.slf4j.event.Level.INFO
        }

        // Client & Server runs contain default addons for ease.
        // Data + Game Test focus purely on the core mod.
        create("client") {
            client()
            loadedMods = listOf(modEnderio)
        }

        create("server"){
            server()
            loadedMods = listOf(modEnderio)

            gameDirectory = layout.projectDirectory.file("run/server").asFile
        }

        val data by creating {
            clientData()
            loadedMods = listOf(modEnderio)

            programArguments.addAll(
                    "--mod", "enderio",
                    "--all",
                    "--output", file("src/generated/resources").absolutePath,
                    "--existing", file("src/main/resources").absolutePath,
            )
        }

        create("gameTestServer"){
            type = "gameTestServer"
            loadedMods = listOf(modEnderio, modEnderioGametests)
            sourceSet = sourceSets["gametest"]

            // Where the test framework's JUnitSummaryDumper writes its XML, for CI reporting.
            systemProperty("enderio.gametest.junit_dir", layout.buildDirectory.dir("test-results/gameTestServer").get().asFile.absolutePath)
        }

        // Useful for debugging tests, but will include the gametest datapack so I separated the run config.
        create("gameTestClient"){
            client()
            loadedMods = listOf(modEnderio, modEnderioGametests)
        }
    }

    unitTest {
        enable()
        testedMod = modEnderio
    }
}

// Expand variables in mods.toml
val minecraftVersionRange: String by project
var generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = mapOf(
            "mod_version" to project.version,
            "minecraft_version_range" to minecraftVersionRange,
            "neoforge_version" to neoforgeVersionRange,
            "ftb_ultimine_version_range" to libs.versions.ftbUltimine.get(),
            "curios_version_range" to libs.versions.curios.get()
    )

    inputs.properties(replaceProperties)
    into("build/generated/sources/modMetadata")

    from("src/main/templates") {
        filesMatching("META-INF/neoforge.mods.toml") {
            expand(replaceProperties)
        }
    }

    from("${rootDir}/docs/img/") {
        include("logo.png")
    }
}

// Add results to source set and to IDE sync
sourceSets.main.get().resources.srcDir(generateModMetadata)
neoForge.ideSyncTask(generateModMetadata)

tasks {
    test {
        jvmArgs("-javaagent:${mockitoAgent.asPath}")
    }
}

tasks.named<Jar>("jar") {
    // FIXME: Temporary - shipping datagen classes with build again for Endergy.
    from(sourceSets["datagen"].output)
}

tasks.withType<Jar> {
    manifest {
        attributes(mapOf(
                "Specification-Title" to "Ender IO",
                "Specification-Vendor" to "Team Ender IO",
                "Specification-Version" to "1",
                "Implementation-Title" to project.name,
                "Implementation-Version" to project.version,
                "Implementation-Vendor" to "Team Ender IO",
                "Implementation-Timestamp" to SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ").format(Date())
        ))
    }
}

tasks.register<Jar>("apiJar") {
    archiveClassifier.set("api")

    from(sourceSets["main"].output)
    from(sourceSets["main"].allJava)
    include("com/enderio/enderio/api/**")
}

tasks.register<Jar>("sourcesJar") {
    archiveClassifier.set("sources")
    from(sourceSets["main"].allJava)
}

tasks.build {
    dependsOn(tasks["apiJar"])
    dependsOn(tasks["sourcesJar"])
}

publishing {
    publications {
        create<MavenPublication>(project.name) {
            groupId = "com.enderio"
            artifactId = project.name
            version = "${project.version}"

            from(components["java"])
            artifact(tasks["apiJar"])
            artifact(tasks["sourcesJar"])

            pom {
                name.set("EnderIO")
                description.set("Ender IO")
                url.set("https://github.com/Team-EnderIO/EnderIO")

                licenses {
                    license {
                        name.set("Unlicense")
                        url.set("https://github.com/Team-EnderIO/EnderIO/blob/dev/1.21.1/LICENSE.txt")
                    }
                }

                scm {
                    url.set("https://github.com/Team-EnderIO/EnderIO.git")
                }
            }
        }
    }
}
