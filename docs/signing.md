# Signing

Create a @:api(com.magine.http4s.aws.CredentialsProvider) and use @:api(com.magine.http4s.aws.AwsSigningClient$) to wrap an existing client. Requests are then automatically signed for the provided region and service before they are passed to the specified `Client`.

```scala mdoc:compile-only
import cats.effect.IO
import cats.effect.IOApp
import cats.effect.Resource
import com.magine.aws.Region
import com.magine.http4s.aws.AwsServiceName
import com.magine.http4s.aws.AwsSigningClient
import com.magine.http4s.aws.CredentialsProvider
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.Request
import org.http4s.client.Client

object Main extends IOApp.Simple {
  def client: Resource[IO, Client[IO]] =
    for {
      client <- EmberClientBuilder.default[IO].build
      provider <- CredentialsProvider.default(client)
      region = Region.EU_WEST_1
      serviceName = AwsServiceName.Elasticsearch
      signingClient = AwsSigningClient(provider, region, serviceName)(client)
    } yield signingClient

  def request: Request[IO] =
    Request()

  def run: IO[Unit] =
    client.use(_.expect[Unit](request))
}
```

Refer to [credentials](credentials.md) for the available credentials providers.

To sign requests without wrapping a client, use @:api(com.magine.http4s.aws.AwsSigning) instead.

## Chunked Uploads

For chunked uploads, set `Transfer-Encoding: chunked` and set the `X-Amz-Decoded-Content-Length` header to the total length of the request body. In this case, avoid setting the `Content-Length` header, since it will then also have to account for the signing content length.

```scala mdoc:compile-only
import cats.effect.IO
import com.magine.http4s.aws.headers.`X-Amz-Decoded-Content-Length`
import fs2.Stream
import org.http4s.Request
import org.http4s.TransferCoding
import org.http4s.headers.`Transfer-Encoding`

def chunkedRequest(body: Stream[IO, Byte], contentLength: Long): Request[IO] =
  Request[IO]()
    .withBodyStream(body)
    .putHeaders(
      `Transfer-Encoding`(TransferCoding.chunked),
      `X-Amz-Decoded-Content-Length`(contentLength)
    )
```

If the `X-Amz-Decoded-Content-Length` header is missing for a chunked request, signing fails with a @:api(com.magine.http4s.aws.MissingContentLength) error. Each chunk is signed separately, and chunks of the request body are combined to at least 8 KiB (8192 bytes) before signing, which is the minimum supported chunk size.

## Presigning Requests

If presigning of requests is necessary, use @:api(com.magine.http4s.aws.AwsPresigning). Presigned requests carry the signature in query parameters, expire after the specified expiry, and can for example be used to create URLs with temporary access to Amazon S3 objects.

```scala mdoc:compile-only
import cats.effect.IO
import cats.effect.IOApp
import cats.effect.Resource
import com.magine.aws.Region
import com.magine.http4s.aws.AwsPresigning
import com.magine.http4s.aws.AwsServiceName
import com.magine.http4s.aws.CredentialsProvider
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.Request
import scala.concurrent.duration.*

object Main extends IOApp.Simple {
  def presigning: Resource[IO, AwsPresigning[IO]] =
    for {
      client <- EmberClientBuilder.default[IO].build
      provider <- CredentialsProvider.default(client)
      region = Region.EU_WEST_1
      serviceName = AwsServiceName.S3
      expiry = 5.minutes
      presigning = AwsPresigning(provider, region, serviceName, expiry)
    } yield presigning

  def request: Request[IO] =
    Request()

  def run: IO[Unit] =
    presigning
      .use(_.presign(request))
      .map(_.uri.renderString)
      .flatMap(IO.println)
}
```
