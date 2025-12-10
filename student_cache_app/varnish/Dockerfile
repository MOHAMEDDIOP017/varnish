FROM varnish:7.4

# Copie du fichier de configuration Varnish (VCL)
COPY default.vcl /etc/varnish/default.vcl

# Varnish écoute sur le port 80 par défaut
EXPOSE 80

CMD ["varnishd", "-F", "-a", ":80", "-T", "localhost:6082", "-f", "/etc/varnish/default.vcl"]
