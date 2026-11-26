/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2025
 */

package ch.epfl.kis.polywiki.system;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;

/**
 * Filter to set correct Content-Type for static files (CSS, JS, etc.)
 * This ensures that static files are served with the correct MIME type
 * even when processed by the DispatcherServlet/StaticController skip.
 * Uses a response wrapper to prevent the Content-Type from being overwritten.
 */
public class StaticContentTypeFilter implements Filter
{
  @Override
  public void init(FilterConfig filterConfig) throws ServletException
  {
    // No initialization needed
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException
  {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    String requestURI = httpRequest.getRequestURI();

    // Determine the correct Content-Type based on file extension
    final String contentType = determineContentType(requestURI);

    // If we have a Content-Type for this file, ensure it's set correctly
    // This filter runs BEFORE the DispatcherServlet, so we can override any incorrect Content-Type
    if (contentType != null)
    {
      // Wrap the response to intercept and correct the Content-Type
      HttpServletResponseWrapper wrappedResponse = new HttpServletResponseWrapper(httpResponse)
      {
        @Override
        public void setContentType(String type)
        {
          // Always use our predefined Content-Type, ignore any attempts to change it
          super.setContentType(contentType);
        }

        @Override
        public String getContentType()
        {
          return contentType;
        }

        @Override
        public void setHeader(String name, String value)
        {
          // Override Content-Type header if it's being set
          if ("Content-Type".equalsIgnoreCase(name))
          {
            super.setHeader(name, contentType);
          }
          else
          {
            super.setHeader(name, value);
          }
        }

        @Override
        public void addHeader(String name, String value)
        {
          // Override Content-Type header if it's being added
          if ("Content-Type".equalsIgnoreCase(name))
          {
            super.setHeader(name, contentType);
          }
          else
          {
            super.addHeader(name, value);
          }
        }
      };

      chain.doFilter(request, wrappedResponse);
      
      // Ensure Content-Type is set correctly even after the chain
      if (!httpResponse.isCommitted())
      {
        httpResponse.setContentType(contentType);
      }
    }
    else
    {
      // No special handling needed, proceed normally
      chain.doFilter(request, response);
    }
  }

  /**
   * Determines the Content-Type based on the file extension in the request URI.
   *
   * @param requestURI the request URI
   * @return the Content-Type string, or null if no specific type is needed
   */
  private String determineContentType(String requestURI)
  {
    if (requestURI.endsWith(".css"))
    {
      return "text/css; charset=UTF-8";
    }
    else if (requestURI.endsWith(".js"))
    {
      return "application/javascript; charset=UTF-8";
    }
    else if (requestURI.endsWith(".json"))
    {
      return "application/json; charset=UTF-8";
    }
    else if (requestURI.endsWith(".png"))
    {
      return "image/png";
    }
    else if (requestURI.endsWith(".jpg") || requestURI.endsWith(".jpeg"))
    {
      return "image/jpeg";
    }
    else if (requestURI.endsWith(".gif"))
    {
      return "image/gif";
    }
    else if (requestURI.endsWith(".svg"))
    {
      return "image/svg+xml";
    }
    else if (requestURI.endsWith(".ico"))
    {
      return "image/x-icon";
    }
    return null;
  }

  @Override
  public void destroy()
  {
    // No cleanup needed
  }
}

