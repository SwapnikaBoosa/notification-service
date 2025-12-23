package com.example.demo.security;

	import java.util.Date;
	import java.util.HashMap;
	import java.util.Map;
	import java.util.function.Function;

	import javax.crypto.SecretKey;

	import org.springframework.beans.factory.annotation.Value;
	import org.springframework.stereotype.Component;



	import io.jsonwebtoken.Claims;
	import io.jsonwebtoken.Jwts;
	import io.jsonwebtoken.io.Decoders;
	import io.jsonwebtoken.security.Keys;

	@Component
	public class JwtService {

		@Value("${jwt.expiration}")
		private long jwtExpiration;

		@Value("${jwt.secret}")
		private String secretKeyBase64;
		
		@Value("${jwt.internal.secret}")
		private String internalSecretKeyBase64;

		
		// Extract username (staffId) from the token
		public String extractUsername(String token) {
			return extractClaim(token, Claims::getSubject);
		}

		// Extract any specific claim from token
		public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
			final Claims claims = extractAllClaims(token);
			return claimsResolver.apply(claims);
		}

		// Generate token with only username
		public String generateToken(String username) {
		    return generateToken(new HashMap<>(), username);
		}
		
		
		// Generate token with  username+role
		public String generateToken(String username ,String role) {
			Map<String, Object> claims = new HashMap<>();
			 claims.put("role", role);
			 return buildToken(claims, username, jwtExpiration);
		}
		
		

		// Generate token with extra claims
		public String generateToken(Map<String, Object> extraClaims, String username) {
			return buildToken(extraClaims, username, jwtExpiration);
		}
		
		
		//Generate interal token with only servicename
		public String generateInternalToken(String username)
		{
			Map<String, Object> claims = new HashMap<>();
			claims.put("authority", "INTERNAL_SERVICE");
			
			 String token = buildToken(claims, username, jwtExpiration, getInternalKey());
			 System.out.println("Generated INTERNAL TOKEN for " + username + ": " + token);

			    return token;
		}
		

		// Build token with username + expiry time(normal user )
		private String buildToken(Map<String, Object> extraClaims, String username, long expiration) 
		{
			return Jwts.builder()
					.claims(extraClaims)
					.subject(username)
					.issuedAt(new Date(System.currentTimeMillis()))
			        .expiration(new Date(System.currentTimeMillis() + expiration))
			        .signWith(getSignInKey())
			        .compact();
		}
		
		//overloaded method for internal key
		private String buildToken(Map<String, Object> extraClaims, String subject, long expiration, SecretKey key) {
		    return Jwts.builder()
		            .claims(extraClaims)
		            .subject(subject)
		            .issuedAt(new Date(System.currentTimeMillis()))
		            .expiration(new Date(System.currentTimeMillis() + expiration))
		            .signWith(key)
		            .compact();
		}
		
		
		

		// Validate token - check username and expiry
		public boolean isTokenValid(String token, String username) {
			final String usernameFromToken = extractUsername(token);
			return (usernameFromToken.equals(username)) && !isTokenExpired(token);
		}

		// Check if token expired
		private boolean isTokenExpired(String token) {
			return extractExpiration(token).before(new Date());
		}

		// Extract token expiration date
		private Date extractExpiration(String token) {
			return extractClaim(token, Claims::getExpiration);
		}

		// Extract all claims (payload part of JWT)
		private Claims extractAllClaims(String token) {
			return Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token).getPayload();
		}

		// Get secret signing key from Base64 encoded string
		private SecretKey getSignInKey() {
			byte[] keyBytes = Decoders.BASE64.decode(secretKeyBase64);
			return Keys.hmacShaKeyFor(keyBytes);
		}
		
		//  Key for internal service tokens
	    private SecretKey getInternalKey() {
	        byte[] keyBytes = Decoders.BASE64.decode(internalSecretKeyBase64);
	        return Keys.hmacShaKeyFor(keyBytes);
	    }
	}

	
	

