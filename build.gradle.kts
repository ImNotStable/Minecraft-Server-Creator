// build-logic is an included build, so `check` skips its tests unless the root depends on them.
plugins { base }

tasks.named("check") { dependsOn(gradle.includedBuild("build-logic").task(":test")) }
