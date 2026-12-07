package com.jillesvangurp.kotlinopencage.manual

internal const val berlinMatch = """
{
  "status": {"code": 200, "message": "OK"},
  "total_results": 1,
  "rate": {"limit": 2500, "remaining": 2499, "reset": 1796688000},
  "request": {"language": "de", "address_only": "1"},
  "timestamp": {"created_unix": 1796601600},
  "licenses": [{"name": "see attribution guide", "url": "https://opencagedata.com/credits"}],
  "results": [{
    "formatted": "Wattstraße 11, 13355 Berlin, Deutschland",
    "confidence": 9,
    "distance_from_q": {"meters": 11},
    "components": {"_type": "building", "city": "Berlin", "country_code": "de", "postcode": "13355"},
    "geometry": {"lat": 52.5412642, "lng": 13.3905952},
    "bounds": {
      "southwest": {"lat": 52.54117, "lng": 13.39055},
      "northeast": {"lat": 52.54127, "lng": 13.39065}
    },
    "annotations": {
      "timezone": {"name": "Europe/Berlin"},
      "NUTS": {"NUTS0": {"code": "DE"}, "NUTS3": {"code": "DE300"}},
      "roadinfo": {"road": "Wattstraße", "speed_in": "km/h", "maxspeed": 30}
    }
  }]
}
"""

internal const val noMatches = """
{"status": {"code": 200, "message": "OK"}, "total_results": 0, "results": []}
"""

internal const val digipinMatch = """
{
  "status": {"code": 200, "message": "OK"},
  "total_results": 1,
  "results": [{
    "formatted": "32C-849-5CKC, Taj Ganj, Agra, India",
    "confidence": 10,
    "components": {"digipin": "32C-849-5CKC"},
    "annotations": {"DIGIPIN": "32C-849-5CKC"},
    "geometry": {"lat": 27.175001, "lng": 78.042105}
  }]
}
"""

internal const val locodeMatch = """
{
  "status": {"code": 200, "message": "OK"},
  "total_results": 1,
  "results": [{"formatted": "Bremerhaven, Germany", "confidence": 3}]
}
"""

internal const val berlinSuggestions = """
{
  "status": {"code": 200, "message": "OK"},
  "total_results": 1,
  "results": [{
    "name": "Berlin", "formatted": "Berlin, Deutschland", "_type": "city",
    "geometry": {"lat": "52.51704", "lng": "13.38886"},
    "bounds": {
      "southwest": {"lat": "52.33824", "lng": "13.08835"},
      "northeast": {"lat": "52.67551", "lng": "13.76116"}
    }
  }]
}
"""

internal const val temporarilyLimited = """
{"status": {"code": 429, "message": "too many requests"}}
"""
