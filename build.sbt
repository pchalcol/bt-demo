organization := "com.example"
scalaVersion := "2.13.18"
version      := "0.1.0-SNAPSHOT"

lazy val root = (project in file("."))
  .settings(
    name := "bt-demo",
    libraryDependencies ++= Seq(
      // Bigtable
      "com.google.cloud"          %  "google-cloud-bigtable"     % "2.60.0",
      "com.google.cloud.bigtable" %  "bigtable-hbase-2.x-hadoop" % "2.15.2"
        exclude("org.slf4j", "slf4j-reload4j"),

      // Logging
      "com.typesafe.scala-logging" %% "scala-logging"    % "3.9.5",
      "ch.qos.logback"             %  "logback-classic"  % "1.5.18",

      // Test
      "com.google.cloud" % "google-cloud-bigtable-emulator" % "0.197.0" % Test,
      "org.scalatest"   %% "scalatest"                      % "3.2.19"  % Test,
    )
  )
