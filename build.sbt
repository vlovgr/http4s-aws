val awsRegionsVersion = "1.2.0"
val caseInsensitiveVersion = "1.5.0"
val catsEffectVersion = "3.7.1"
val catsParseVersion = "1.1.0"
val catsVersion = "2.13.0"
val circeVersion = "0.14.17"
val fs2DataVersion = "1.15.1"
val fs2Version = "3.16.0"
val http4sVersion = "0.23.39"
val literallyVersion = "1.2.0"
val munitCatsEffectVersion = "2.2.1"
val scala213Version = "2.13.18"
val scala3Version = "3.3.9"
val scalaCheckEffectMunitVersion = "2.1.0"
val scodecVersion = "1.2.5"
val slf4jVersion = "2.0.20"
val testcontainersVersion = "2.0.5"
val vaultVersion = "3.7.0"

inThisBuild(
  Seq(
    crossScalaVersions := Seq(scala213Version, scala3Version),
    developers := List(
      tlGitHubDev("jesperoman", "Jesper Öman"),
      tlGitHubDev("vlovgr", "Viktor Rudebeck")
    ),
    githubWorkflowBuildPreamble ++= nativeBrewInstallWorkflowSteps.value,
    githubWorkflowOSes := Seq("ubuntu-latest"),
    githubWorkflowJavaVersions := Seq(JavaSpec.temurin("17")),
    githubWorkflowTargetBranches := Seq("**"),
    githubWorkflowBuildPreamble := Seq(
      WorkflowStep.Run(
        commands = List("/home/linuxbrew/.linuxbrew/bin/brew update"),
        name = Some("Update brew"),
        cond = Some("(matrix.project == 'rootNative') && startsWith(matrix.os, 'ubuntu')")
      )
    ) ++ githubWorkflowBuildPreamble.value,
    nativeBrewInstallCond := Some("matrix.project == 'rootNative'"),
    licenses := Seq(License.Apache2),
    mimaBinaryIssueFilters ++= {
      import com.typesafe.tools.mima.core._
      Seq(
        // format: off
        ProblemFilters.exclude[Problem]("com.magine.http4s.aws.internal.*"),
        /* TODO: Remove below filters for 7.0 release. */
        ProblemFilters.exclude[DirectMissingMethodProblem]("com.magine.http4s.aws.CredentialsProvider.securityTokenService"),
        ProblemFilters.exclude[IncompatibleMethTypeProblem]("com.magine.http4s.aws.CredentialsProvider.securityTokenService"),
        ProblemFilters.exclude[DirectMissingMethodProblem]("com.magine.http4s.aws.AwsPresigning.presignRequest"),
        ProblemFilters.exclude[DirectMissingMethodProblem]("com.magine.http4s.aws.AwsPresigning.apply"),
        ProblemFilters.exclude[DirectMissingMethodProblem]("com.magine.http4s.aws.AwsSigning.signRequest"),
        ProblemFilters.exclude[IncompatibleMethTypeProblem]("com.magine.http4s.aws.CredentialsProvider.credentialsFile"),
        ProblemFilters.exclude[IncompatibleMethTypeProblem]("com.magine.http4s.aws.TokenCodeProvider.default"),
        ProblemFilters.exclude[DirectMissingMethodProblem]("com.magine.http4s.aws.CredentialsProvider.com$magine$http4s$aws$CredentialsProvider$$requestCredentials$default$2$1"),
        ProblemFilters.exclude[DirectMissingMethodProblem]("com.magine.http4s.aws.CredentialsProvider.com$magine$http4s$aws$CredentialsProvider$$$_$requestCredentials$default$2$1")
        // format: on
      )
    },
    organization := "com.magine",
    organizationName := "Magine Pro",
    scalaVersion := scala3Version,
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    startYear := Some(2025),
    tlBaseVersion := "6.8",
    tlCiHeaderCheck := true,
    tlCiScalafixCheck := true,
    tlCiScalafmtCheck := true,
    tlFatalWarnings := true,
    tlJdkRelease := Some(8),
    tlSitePublishBranch := Some("main"),
    versionScheme := Some("early-semver")
  )
)

lazy val root = tlCrossRootProject
  .aggregate(core, s3, unidocs)

lazy val core = crossProject(JVMPlatform, JSPlatform, NativePlatform)
  .in(file("modules/core"))
  .settings(headerSettings)
  .settings(
    name := "http4s-aws",
    libraryDependencies ++= Seq(
      "co.fs2" %%% "fs2-core" % fs2Version,
      "co.fs2" %%% "fs2-io" % fs2Version,
      "com.magine" %%% "aws-regions" % awsRegionsVersion,
      "io.circe" %%% "circe-core" % circeVersion,
      "io.circe" %%% "circe-parser" % circeVersion,
      "org.http4s" %%% "http4s-circe" % http4sVersion,
      "org.http4s" %%% "http4s-client" % http4sVersion,
      "org.http4s" %%% "http4s-core" % http4sVersion,
      "org.scodec" %%% "scodec-bits" % scodecVersion,
      "org.typelevel" %%% "case-insensitive" % caseInsensitiveVersion,
      "org.typelevel" %%% "cats-core" % catsVersion,
      "org.typelevel" %%% "cats-effect-kernel" % catsEffectVersion,
      "org.typelevel" %%% "cats-effect-std" % catsEffectVersion,
      "org.typelevel" %%% "cats-effect-testkit" % catsEffectVersion % Test,
      "org.typelevel" %%% "cats-effect" % catsEffectVersion,
      "org.typelevel" %%% "cats-kernel" % catsVersion,
      "org.typelevel" %%% "cats-parse" % catsParseVersion,
      "org.typelevel" %%% "munit-cats-effect" % munitCatsEffectVersion % Test,
      "org.typelevel" %%% "scalacheck-effect-munit" % scalaCheckEffectMunitVersion % Test,
      "org.typelevel" %%% "vault" % vaultVersion
    )
  )
  .jsSettings(
    tlVersionIntroduced := List("2.13", "3").map(_ -> "6.2.0").toMap,
    scalaJSLinkerConfig ~= (_.withModuleKind(ModuleKind.CommonJSModule))
  )
  .nativeEnablePlugins(ScalaNativeBrewedConfigPlugin)
  .nativeSettings(
    tlVersionIntroduced := List("2.13", "3").map(_ -> "6.5.0").toMap,
    Test / nativeBrewFormulas += "openssl"
  )

lazy val s3 = crossProject(JVMPlatform, JSPlatform, NativePlatform)
  .in(file("modules/s3"))
  .settings(headerSettings)
  .dependsOn(core)
  .settings(
    name := "http4s-aws-s3",
    libraryDependencies ++= Seq(
      "co.fs2" %%% "fs2-core" % fs2Version,
      "com.magine" %%% "aws-regions" % awsRegionsVersion,
      "io.circe" %%% "circe-core" % circeVersion,
      "org.gnieh" %%% "fs2-data-text" % fs2DataVersion,
      "org.gnieh" %%% "fs2-data-xml" % fs2DataVersion,
      "org.http4s" %%% "http4s-client" % http4sVersion,
      "org.http4s" %%% "http4s-core" % http4sVersion,
      "org.http4s" %%% "http4s-ember-client" % http4sVersion % Test,
      "org.scodec" %%% "scodec-bits" % scodecVersion,
      "org.typelevel" %%% "cats-core" % catsVersion,
      "org.typelevel" %%% "cats-effect-kernel" % catsEffectVersion,
      "org.typelevel" %%% "cats-effect" % catsEffectVersion,
      "org.typelevel" %%% "cats-kernel" % catsVersion,
      "org.typelevel" %%% "literally" % literallyVersion,
      "org.typelevel" %%% "munit-cats-effect" % munitCatsEffectVersion % Test,
      "org.typelevel" %%% "scalacheck-effect-munit" % scalaCheckEffectMunitVersion % Test,
      "org.typelevel" %%% "vault" % vaultVersion
    ),
    tlVersionIntroduced := List("2.13", "3").map(_ -> "6.3.0").toMap
  )
  .jsSettings(
    scalaJSLinkerConfig ~= (_.withModuleKind(ModuleKind.CommonJSModule))
  )
  .jvmSettings(
    Test / fork := true,
    libraryDependencies ++= Seq(
      "org.slf4j" % "slf4j-nop" % slf4jVersion % Test,
      "org.testcontainers" % "testcontainers-localstack" % testcontainersVersion % Test
    )
  )
  .nativeEnablePlugins(ScalaNativeBrewedConfigPlugin)
  .nativeSettings(
    tlVersionIntroduced := List("2.13", "3").map(_ -> "6.5.0").toMap,
    Test / nativeBrewFormulas += "openssl"
  )

lazy val docs = project
  .in(file("site"))
  .enablePlugins(TypelevelSitePlugin)
  .dependsOn(core.jvm, s3.jvm)
  .settings {
    import laika.ast.Image
    import laika.ast.InlineSVGIcon
    import laika.ast.LengthUnit.em
    import laika.ast.LengthUnit.px
    import laika.ast.Path.Root
    import laika.ast.Styles
    import laika.config.ApiLinks
    import laika.config.LinkConfig
    import laika.helium.Helium
    import laika.helium.config.ButtonLink
    import laika.helium.config.ColorQuintet
    import laika.helium.config.Favicon
    import laika.helium.config.IconLink
    import laika.helium.config.LinkGroup
    import laika.helium.config.LinkPanel
    import laika.helium.config.ReleaseInfo
    import laika.helium.config.TextLink
    import laika.theme.config.Color
    import org.typelevel.sbt.site.GenericSiteSettings

    Seq(
      crossScalaVersions := Seq(scala3Version),
      libraryDependencies ++= Seq(
        "org.http4s" %% "http4s-ember-client" % http4sVersion
      ),
      Compile / packageDoc / mappings := (unidocs / Compile / packageDoc / mappings).value.map {
        case (file, path) => file -> path.replace('\\', '/')
      },
      laikaConfig ~= (_.withConfigValue(LinkConfig.empty.addApiLinks(ApiLinks("/api/")))),
      laikaIncludeAPI := true,
      tlSiteApiUrl := None,
      tlSitePreview := tlSitePreview.dependsOn(laikaGenerateAPI).value,
      mdocVariables := mdocVariables.value
        .updated("AWS_REGIONS_VERSION", awsRegionsVersion)
        .updated("CATS_PARSE_VERSION", catsParseVersion)
        .updated("CIRCE_VERSION", circeVersion)
        .updated("FS2_DATA_VERSION", fs2DataVersion)
        .updated("HTTP4S_VERSION", http4sVersion)
        .updated("LITERALLY_VERSION", literallyVersion)
        .updated("MAJOR_VERSION", majorVersion(version.value))
        .updated("ORGANIZATION", (ThisBuild / organization).value)
        .updated("SCALA_DOCS_VERSION", majorMinorVersion(scalaVersion.value))
        .updated("SCALA_JS_MAJOR_MINOR_VERSION", scalaJsMajorMinorVersion)
        .updated("SCALA_NATIVE_MAJOR_MINOR_VERSION", scalaNativeMajorMinorVersion)
        .updated("SCALA_PUBLISH_VERSIONS", majorMinorVersions((ThisBuild / crossScalaVersions).value)),
      tlSiteHelium := {
        val gitHubUrl = "https://github.com/vlovgr/http4s-aws"

        val apiIcon = InlineSVGIcon(
          """<svg class="svg-icon" width="100%" height="100%" viewBox="-2.234 0 16 16" version="1.1" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
            |  <!--
            |    Scaladoc logo from Scala 3 (https://github.com/scala/scala3)
            |    Copyright 2012-2026 EPFL
            |    Copyright 2012-2026 Lightbend, Inc. dba Akka
            |    Licensed under Apache 2.0 (https://www.apache.org/licenses/LICENSE-2.0)
            |    Changes: kept only the logo part, cut out the Scala logo, removed hidden shading
            |  -->
            |  <g class="svg-shape">
            |    <path fill-rule="evenodd" d="M11.5308 4.90971V15.0071C11.5308 15.2704 11.4262 15.523 11.24 15.7092C11.0538 15.8954 10.8013 16 10.538 16H0.981693C0.796702 16.0013 0.615271 15.9491 0.4592 15.8498C0.318358 15.761 0.202352 15.6379 0.122042 15.492C0.0417313 15.3462 -0.000258878 15.1823 1.20084e-06 15.0158V0.992875C1.20084e-06 0.729552 0.104606 0.477014 0.290804 0.290816C0.477001 0.104618 0.729539 1.33479e-05 0.992863 1.33479e-05H6.63728C6.68899 -0.000456014 6.74005 0.0114593 6.78621 0.0347633L6.80358 0.0422095L6.82592 0.0546201C6.84079 0.0622531 6.85457 0.0718547 6.86688 0.0831653L11.4589 4.67515C11.4787 4.69916 11.495 4.72591 11.5073 4.75458C11.5261 4.80403 11.5341 4.85691 11.5308 4.90971ZM1.86908 7.37446V10.3059C1.86908 10.0577 9.68786 9.5724 9.68786 8.35118V5.41479C9.68786 6.63601 1.86908 7.12376 1.86908 7.36825M9.68414 3.93054V4.43814C9.68414 5.65936 1.86536 6.14834 1.86536 6.39035V3.46141C1.86536 3.28642 5.8579 2.98732 8.13528 2.38416L9.68414 3.93054ZM1.86908 11.2765V14.2067C1.86908 13.9584 9.68786 13.4744 9.68786 12.2532V9.32178C9.68786 10.543 1.86908 11.032 1.86908 11.2765Z"/>
            |    <path d="M11.5309 4.9097V5.68538C11.5289 5.49046 11.4506 5.30408 11.3128 5.16624C11.175 5.02841 10.9886 4.95012 10.7937 4.94818H6.94631C6.89383 4.94496 6.84256 4.93108 6.79562 4.9074C6.74868 4.88371 6.70705 4.85071 6.67328 4.81042C6.63578 4.76439 6.6102 4.70983 6.59881 4.65156C6.59258 4.62513 6.58967 4.59804 6.59013 4.57089V0.744651C6.59013 0.54823 6.51253 0.35976 6.37422 0.220289C6.23591 0.080818 6.0481 0.00164237 5.85168 5.52132e-06H6.62736C6.67984 -0.000294065 6.73167 0.0116018 6.77877 0.0347555L6.79614 0.0422017L6.81848 0.0546123C6.83335 0.0622453 6.84713 0.0718469 6.85944 0.0831574L11.4514 4.67514C11.4713 4.69915 11.4876 4.7259 11.4998 4.75457C11.5212 4.80346 11.5317 4.85637 11.5309 4.9097Z"/>
            |  </g>
            |</svg>""".stripMargin,
          Some("Scaladoc"),
          Styles("scaladoc")
        )

        val gitHubIcon = InlineSVGIcon(
          """<svg class="svg-icon" width="100%" height="100%" viewBox="0 0 16 16" version="1.1" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
            |  <!--
            |    Bootstrap Icons (https://icons.getbootstrap.com/)
            |    Copyright 2019-2024 The Bootstrap Authors
            |    Licensed under MIT (https://github.com/twbs/icons/blob/main/LICENSE)
            |  -->
            |  <g class="svg-shape">
            |    <path d="M8 0C3.58 0 0 3.58 0 8c0 3.54 2.29 6.53 5.47 7.59.4.07.55-.17.55-.38 0-.19-.01-.82-.01-1.49-2.01.37-2.53-.49-2.69-.94-.09-.23-.48-.94-.82-1.13-.28-.15-.68-.52-.01-.53.63-.01 1.08.58 1.23.82.72 1.21 1.87.87 2.33.66.07-.52.28-.87.51-1.07-1.78-.2-3.64-.89-3.64-3.95 0-.87.31-1.59.82-2.15-.08-.2-.36-1.02.08-2.12 0 0 .67-.21 2.2.82.64-.18 1.32-.27 2-.27s1.36.09 2 .27c1.53-1.04 2.2-.82 2.2-.82.44 1.1.16 1.92.08 2.12.51.56.82 1.27.82 2.15 0 3.07-1.87 3.75-3.65 3.95.29.25.54.73.54 1.48 0 1.07-.01 1.93-.01 2.2 0 .21.15.46.55.38A8.01 8.01 0 0 0 16 8c0-4.42-3.58-8-8-8"/>
            |  </g>
            |</svg>""".stripMargin,
          Some("GitHub"),
          Styles("github")
        )

        val projectLinks = List(
          IconLink.internal(Root / "api" / "com" / "magine" / "http4s" / "aws.html", apiIcon),
          IconLink.external(gitHubUrl, gitHubIcon)
        )

        Helium.defaults
          .extendWith(GenericSiteSettings.themeExtensions.value)
          .site
          .metadata(
            title = Some("Http4s AWS · Functional AWS for Scala"),
            description = Some(
              "AWS SigV4 request signing for http4s, without relying on the AWS SDK."
            ),
            authors = developers.value.map(_.name),
            language = Some("en"),
            version = Some(version.value)
          )
          .site
          .themeColors(
            primary = Color.hex("2c1529"),
            secondary = Color.hex("883a7e"),
            primaryMedium = Color.hex("eecde9"),
            primaryLight = Color.hex("f8f2f7"),
            text = Color.hex("24292e"),
            background = Color.hex("ffffff"),
            bgGradient = (Color.hex("2c1529"), Color.hex("3a1a36"))
          )
          .site
          .messageColors(
            info = Color.hex("883a7e"),
            infoLight = Color.hex("f8ecf6"),
            warning = Color.hex("b1a400"),
            warningLight = Color.hex("fcfacd"),
            error = Color.hex("d83030"),
            errorLight = Color.hex("ffe9e3")
          )
          .site
          .syntaxHighlightingColors(
            base = ColorQuintet(
              Color.hex("f8f8f8"), // background
              Color.hex("717165"), // comments
              Color.hex("333333"), // punctuation
              Color.hex("333333"), // identifiers
              Color.hex("333333") // unclassified
            ),
            wheel = ColorQuintet(
              Color.hex("717171"), // substitutions, annotations
              Color.hex("333333"), // keywords, escape sequences
              Color.hex("990000"), // declaration names
              Color.hex("dd1144"), // literals
              Color.hex("445588") // types
            )
          )
          .site
          .clearFontResources
          .site
          .fontSizes(
            body = px(16),
            code = em(0.85),
            title = px(32),
            header2 = px(24),
            header3 = px(20),
            header4 = px(16),
            small = px(12)
          )
          .site
          .darkMode
          .disabled
          .site
          .layout(topBarHeight = px(50))
          .site
          .topNavigationBar(
            homeLink = IconLink.internal(
              Root / "README",
              InlineSVGIcon(
                IO.read(file("docs/img/logo.svg")).replaceFirst("<svg ", """<svg aria-hidden="true" """)
              ),
              text = Some("Http4s AWS"),
              options = Styles("home-link")
            ),
            navLinks = projectLinks,
            highContrast = true
          )
          .site
          .internalCSS(Root / "css")
          .site
          .favIcons(
            Favicon.external("https://vlovgr.github.io/http4s-aws/img/logo.png", "180x180", "image/png"),
            Favicon.internal(Root / "img" / "logo.svg")
          )
          .site
          .landingPage(
            logo = Some(
              Image.internal(Root / "img" / "logo.svg", height = Some(px(150)), alt = Some(""))
            ),
            title = Some("Http4s AWS"),
            subtitle = Some("Functional AWS for Scala"),
            latestReleases = tlLatestVersion.value.toList.map(ReleaseInfo("Latest Release", _)),
            license = Some("Apache 2.0"),
            titleLinks = Seq(
              ButtonLink.internal(Root / "overview.md", "Documentation"),
              LinkGroup.create(projectLinks.head, projectLinks.tail: _*)
            ),
            linkPanel = Some(
              LinkPanel(
                "Documentation",
                TextLink.internal(Root / "overview.md", "Overview"),
                TextLink.internal(Root / "signing.md", "Signing"),
                TextLink.internal(Root / "credentials.md", "Credentials"),
                TextLink.internal(Root / "services" / "s3.md", "Services")
              )
            ),
            projectLinks = Seq(TextLink.external(s"$gitHubUrl/releases", "Releases"))
          )
          .site
          .footer()
          .site
          .pageNavigation(sourceBaseURL = Some("https://github.com/vlovgr/http4s-aws/tree/main/docs"))
      }
    )
  }

lazy val unidocs = project
  .enablePlugins(TypelevelUnidocPlugin)
  .settings(
    name := "http4s-aws-docs",
    crossScalaVersions := Seq(scala3Version),
    semanticdbEnabled := false,
    ScalaUnidoc / unidoc / unidocProjectFilter := inProjects(core.jvm, s3.jvm),
    ScalaUnidoc / unidoc / apiMappings := {
      val docsApiUrl = apiURL.value.map(_.toString)
      (ScalaUnidoc / unidoc / apiMappings).value.filterNot { case (_, url) =>
        docsApiUrl.contains(url.toString)
      }
    },
    ScalaUnidoc / unidoc / scalacOptions := {
      val docVersion = tlLatestVersion.value.getOrElse(version.value)
      val logo = (LocalRootProject / baseDirectory).value / "docs" / "img" / "logo.svg"
      val options = (ScalaUnidoc / unidoc / scalacOptions).value.filterNot { option =>
        option == "-Werror" || option == "-Wvalue-discard" || option.startsWith("-Ykind-projector")
      }
      val projectOptions = withOption(options, "-project", "Http4s AWS")
      withOption(projectOptions, "-project-version", s"v$docVersion") ++ Seq(
        "-comment-syntax:wiki",
        "-doc-canonical-base-url:https://vlovgr.github.io/http4s-aws/api/",
        "-project-footer:Licensed under Apache License, Version 2.0.",
        s"-project-logo:${logo.getAbsolutePath}",
        "-social-links:github::https://github.com/vlovgr/http4s-aws"
      )
    }
  )

lazy val headerSettings = Seq(
  headerLicense := Some(
    HeaderLicense.Custom(
      "Copyright 2025 Magine Pro\n" +
        HeaderLicense.ALv2("2026", "Viktor Rudebeck", HeaderLicenseStyle.Detailed).text
    )
  )
)

def majorVersion(version: String): String = {
  val parts = version.split('.')
  val major = parts(0)
  major
}

def majorMinorVersion(version: String): String = {
  val parts = version.split('.')
  val (major, minor) = (parts(0), parts(1))
  s"$major.$minor"
}

def majorMinorVersions(versions: Seq[String]): String = {
  val scalaVersions = versions.map(majorMinorVersion)
  if (scalaVersions.size <= 2) scalaVersions.mkString(" and ")
  else scalaVersions.init.mkString(", ") ++ " and " ++ scalaVersions.last
}

def withOption(
  options: Seq[String],
  name: String,
  value: String
): Seq[String] =
  options.indexOf(name) match {
    case -1 => options ++ Seq(name, value)
    case index => options.updated(index + 1, value)
  }

lazy val scalaJsMajorMinorVersion =
  """"org.scala-js" % "sbt-scalajs" % "([^"]+)"""".r
    .findFirstMatchIn(IO.read(file("project/plugins.sbt")))
    .map(_.group(1))
    .flatMap(CrossVersion.partialVersion)
    .map { case (major, minor) => s"$major.$minor" }
    .getOrElse(throw new MessageOnlyException("unable to determine Scala.js plugin version"))

lazy val scalaNativeMajorMinorVersion =
  """"org.scala-native" % "sbt-scala-native" % "([^"]+)"""".r
    .findFirstMatchIn(IO.read(file("project/plugins.sbt")))
    .map(_.group(1))
    .flatMap(CrossVersion.partialVersion)
    .map { case (major, minor) => s"$major.$minor" }
    .getOrElse(throw new MessageOnlyException("unable to determine Scala Native plugin version"))
