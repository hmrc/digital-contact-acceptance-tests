import sbt.*

object Dependencies {

  val test: Seq[ModuleID] = Seq(
    "uk.gov.hmrc"       %% "ui-test-runner"          % "0.58.0" % Test,
    "org.playframework" %% "play-ahc-ws-standalone"  % "3.0.14" % Test,
    "org.playframework" %% "play-json"               % "3.0.6"  % Test,
    "org.mongodb.scala"  % "mongo-scala-driver_2.13" % "5.17.0" % Test,
    "commons-codec"      % "commons-codec"           % "1.23.0" % Test
  )
}
