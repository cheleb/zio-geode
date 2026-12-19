import sbt.TestFramework

val scala3Version = "3.10.1"

inThisBuild(
  Seq(
    scalaVersion := scala3Version,
    version := "0.1.0-SNAPSHOT",
    organization := "dev.cheleb"
  )
)

lazy val root = project
  .in(file("."))
  .aggregate(core, forkedTests)

lazy val core = coreProject("zio-geode", "core")
  .settings(
    libraryDependencies ++= Seq(
      "dev.zio" %% "zio" % "2.1.28",
      "dev.zio" %% "zio-streams" % "2.1.28",
      "dev.zio" %% "zio-config" % "4.1.3",
      "dev.zio" %% "zio-config-magnolia" % "4.1.3",
      "dev.zio" %% "zio-config-typesafe" % "4.1.3",
      "org.apache.geode" % "geode-core" % "1.15.6",
      "org.apache.geode" % "geode-cq" % "1.15.6",
      "org.slf4j" % "log4j-over-slf4j" % "2.0.20" % Test,
      "org.apache.logging.log4j" % "log4j-core" % "2.26.1" % Test,
      "ch.qos.logback" % "logback-classic" % "1.6.10" % Test,
      "dev.zio" %% "zio-test" % "2.1.28" % Test,
      "dev.zio" %% "zio-test-sbt" % "2.1.28" % Test
    ),
    testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework"),
    Test / fork := true
  )

lazy val forkedTests = coreProject("zio-geode-forked-tests", "forked-tests")
  .dependsOn(core)
  .settings(
    libraryDependencies ++= Seq(
      "org.slf4j" % "log4j-over-slf4j" % "2.0.20" % Test,
      "org.apache.logging.log4j" % "log4j-core" % "2.26.1" % Test,
      "ch.qos.logback" % "logback-classic" % "1.6.10" % Test,
      "dev.zio" %% "zio-test" % "2.1.28" % Test,
      "dev.zio" %% "zio-test-sbt" % "2.1.28" % Test
    ),
    testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework"),
    Test / fork := true,
    Test / testForkedParallel := true,
    Test / parallelExecution := false
  )

def coreProject(projectId: String, folder: String) =
  Project(id = projectId, base = file("modules/" + folder))
