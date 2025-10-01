!define FD_STDIO "16384"
:fopen
    pop @X ; pszFileName
    syscall 13 @X 0
rsr

:fgets
    pop @X ; dbBufLen
    pop @Y ; phFile
    syscall 14 @Y @X
rsr

:fin
    pop @X ; phFile
    syscall 15 @X 0
rsr

:fputs
    pop @X ; pszMsg
    pop @Y ; phFile
    syscall 16 @Y @X
rsr

:fputd
    pop @X ; db
    pop @Y ; phFile
    syscall 17 @Y @X
rsr

:fputc
    pop @X ; ch
    pop @Y ; phFile
    syscall 18 @Y @X
rsr

:fputint
    pop @X ; n
    pop @Y ; phFile
    syscall 19 @Y @X
rsr

:fputintf
    pop @X ; rdx
    pop @Y ; n
    pop @Z ; phFile
    push @X
    syscall 20 @Z @Y
rsr

:fclose
    pop @X ; phFile
    syscall 21 @X 0
rsr

:fflush
    pop @X ; phFile
    syscall 22 @X 0
rsr

:fgetc
    pop @X ; phFile
    syscall 24
rsr