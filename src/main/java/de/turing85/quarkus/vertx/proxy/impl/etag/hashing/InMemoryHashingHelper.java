package de.turing85.quarkus.vertx.proxy.impl.etag.hashing;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

import io.vertx.core.Future;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.streams.ReadStream;
import io.vertx.httpproxy.Body;
import io.vertx.httpproxy.MediaType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class InMemoryHashingHelper implements HashingHelper {
  private final MessageDigest digest;
  private final Buffer buffer;

  public static Future<InMemoryHashingHelper> of(final String algorithm) {
    final MessageDigest digest;
    try {
      digest = MessageDigest.getInstance(algorithm);
    } catch (NoSuchAlgorithmException e) {
      return Future.failedFuture(e);
    }
    return Future.succeededFuture(new InMemoryHashingHelper(digest, Buffer.buffer()));
  }

  @Override
  public Body body(final String mediaType) {
    return Body.body(buffer, Optional.ofNullable(mediaType).map(MediaType::parse).orElse(null));
  }

  @Override
  public byte[] digest() {
    return digest.digest();
  }

  @Override
  public void handleBuffer(final Buffer data, final ReadStream<Buffer> bodyStream) {
    digest.update(data.getBytes());
    buffer.appendBuffer(data);
  }
}
