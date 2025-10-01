!include "stdlib/io.asm"

:main
    jsr :in
    mov @R0 $
    jsr :in
    mov @R1 $
   !define A "ADD @R0 @R1\nPUSH $\nJSR :putd"
    A