package com.sparrowmarket.store;

/**
 * Public key of the catalog (RSA, from catalog-public.xml): Modulus and Exponent in base64.
 * It is not secret. The matching private key lives only in the CATALOG_PRIVATE_KEY secret of SPRLib3264.
 */
final class CatalogKey {
    static final String MODULUS = "zqRcuXvXFFMdFF2osvr4lPz7DEXFkBxgVLm+hPll2RyJ4jw2mlUxo0mQL9WDtCzp3fxEnmUYLxihu2pe70bhmGtSR6M8WPq+9ww1Ajyxt6x7lNc7omZX2mdqUSlmZD5hIapa/fswa8ns6z2GDwqQKlDk9HlqP8ZDLuwbFB5m/fTjnlyxWELG9O5WkoIIPjcaRXAGeQlY1oYh6/IP/kYHHcLXQhxH4AZ/8P+2c/Oe3ACx9GB/Tp0Lpj+qAL96VL2XAvyM+v1BLktc56GSJvGDDdHDVatZ7mRwS6QEN2neHftan4quJaahXqlKtxZOIvV5FcN5lsFVhfwq3TkXWqyJrQ==";
    static final String EXPONENT = "AQAB";

    private CatalogKey() {}
}
